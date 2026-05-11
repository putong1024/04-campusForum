<template>
  <div class="campus-notice-page">
    <el-card>
      <template #header>
        <div class="card-header">
          <span>校园公告管理</span>
          <el-button type="primary" @click="handleAdd">新增公告</el-button>
        </div>
      </template>
      <el-table :data="notices" v-loading="loading" border>
        <el-table-column prop="id" label="ID" width="80" />
        <el-table-column prop="type" label="类型" width="120">
          <template #default="{ row }">
            <el-tag v-if="row.type === 1" type="success">校历</el-tag>
            <el-tag v-else-if="row.type === 2" type="info">校车时间</el-tag>
            <el-tag v-else-if="row.type === 3" type="warning">校园地图</el-tag>
            <el-tag v-else-if="row.type === 4" type="danger">通知</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="title" label="标题" width="200" />
        <el-table-column prop="isEnabled" label="状态" width="100">
          <template #default="{ row }">
            <el-tag v-if="row.isEnabled === 1" type="success">已启用</el-tag>
            <el-tag v-else type="info">已禁用</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="createTime" label="创建时间" width="180">
          <template #default="{ row }">
            {{ formatDateTime(row.createTime) }}
          </template>
        </el-table-column>
        <el-table-column prop="updateTime" label="更新时间" width="180">
          <template #default="{ row }">
            {{ formatDateTime(row.updateTime) }}
          </template>
        </el-table-column>
        <el-table-column label="操作" width="300">
          <template #default="{ row }">
            <el-button size="small" @click="handleEdit(row)">编辑</el-button>
            <el-button
              v-if="row.isEnabled === 1"
              size="small"
              type="warning"
              @click="handleDisable(row)"
            >
              下架
            </el-button>
            <el-button
              v-else
              size="small"
              type="success"
              @click="handleEnable(row)"
            >
              上架
            </el-button>
            <el-button size="small" type="danger" @click="handleDelete(row)">
              删除
            </el-button>
          </template>
        </el-table-column>
        <template #empty>
          <el-empty description="暂无公告数据" />
        </template>
      </el-table>
      <el-pagination
        v-model:current-page="current"
        v-model:page-size="size"
        :total="total"
        @current-change="loadNotices"
        style="margin-top: 20px; justify-content: center"
      />
    </el-card>

    <!-- 新增/编辑对话框 -->
    <el-dialog
      v-model="showDialog"
      :title="editingItem ? '编辑公告' : '新增公告'"
      width="800px"
    >
      <el-form :model="form" label-width="100px">
        <el-form-item label="类型" required>
          <el-select v-model="form.type" placeholder="选择类型" style="width: 100%">
            <el-option label="校历" :value="1" />
            <el-option label="校车时间" :value="2" />
            <el-option label="校园地图" :value="3" />
            <el-option label="通知" :value="4" />
          </el-select>
        </el-form-item>
        <el-form-item label="标题" required>
          <el-input v-model="form.title" />
        </el-form-item>
        <el-form-item label="内容">
          <el-input v-model="form.content" type="textarea" :rows="6" />
        </el-form-item>
        <el-form-item label="图片">
          <el-upload
            :action="uploadUrl"
            :headers="uploadHeaders"
            :on-success="handleImageSuccess"
            :before-upload="beforeImageUpload"
            :show-file-list="false"
            accept="image/*"
          >
            <el-button type="primary">上传图片</el-button>
            <div v-if="form.imageUrl" style="margin-top: 10px">
              <el-image :src="form.imageUrl" style="max-width: 200px; max-height: 200px" />
              <el-button
                type="text"
                style="margin-left: 10px"
                @click="form.imageUrl = ''"
              >
                删除
              </el-button>
            </div>
          </el-upload>
        </el-form-item>
        <el-form-item label="文件">
          <el-upload
            :action="fileUploadUrl"
            :headers="uploadHeaders"
            :on-success="handleFileSuccess"
            :before-upload="beforeFileUpload"
            :show-file-list="false"
          >
            <el-button type="primary">上传文件</el-button>
            <div v-if="form.fileUrl" style="margin-top: 10px">
              <el-link :href="form.fileUrl" target="_blank">{{ form.fileUrl }}</el-link>
              <el-button
                type="text"
                style="margin-left: 10px"
                @click="form.fileUrl = ''"
              >
                删除
              </el-button>
            </div>
          </el-upload>
        </el-form-item>
        <el-form-item label="状态">
          <el-radio-group v-model="form.isEnabled">
            <el-radio :label="1">启用</el-radio>
            <el-radio :label="0">禁用</el-radio>
          </el-radio-group>
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="showDialog = false">取消</el-button>
        <el-button type="primary" @click="handleSave">保存</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted, computed } from 'vue'
import { campusNoticeApi } from '@/api'
import { ElMessage, ElMessageBox } from 'element-plus'
import { formatDateTime } from '@/utils/formatTime'
import { useAdminStore } from '@/store/admin'

const adminStore = useAdminStore()
const notices = ref([])
const loading = ref(false)
const current = ref(1)
const size = ref(10)
const total = ref(0)
const showDialog = ref(false)
const editingItem = ref(null)

const form = reactive({
  type: 1,
  title: '',
  content: '',
  imageUrl: '',
  fileUrl: '',
  isEnabled: 1
})

const uploadUrl = computed(() => {
  return '/api/file/upload/image'
})

const fileUploadUrl = computed(() => {
  return '/api/file/upload/file'
})

const uploadHeaders = computed(() => {
  return {
    Authorization: `Bearer ${adminStore.token || ''}`
  }
})

const loadNotices = async () => {
  loading.value = true
  try {
    const res = await campusNoticeApi.list({
      current: current.value,
      size: size.value
    })
    notices.value = res.data?.records || []
    total.value = res.data?.total || 0
  } catch (error) {
    ElMessage.error('加载公告列表失败')
    notices.value = []
    total.value = 0
  } finally {
    loading.value = false
  }
}

const handleAdd = () => {
  editingItem.value = null
  Object.assign(form, {
    type: 1,
    title: '',
    content: '',
    imageUrl: '',
    fileUrl: '',
    isEnabled: 1
  })
  showDialog.value = true
}

const handleEdit = (row) => {
  editingItem.value = row
  Object.assign(form, {
    type: row.type,
    title: row.title,
    content: row.content || '',
    imageUrl: row.imageUrl || '',
    fileUrl: row.fileUrl || '',
    isEnabled: row.isEnabled
  })
  showDialog.value = true
}

const handleSave = async () => {
  if (!form.title || !form.type) {
    ElMessage.warning('请填写必填项')
    return
  }
  try {
    const data = {
      ...form
    }
    if (editingItem.value) {
      data.id = editingItem.value.id
    }
    await campusNoticeApi.save(data)
    ElMessage.success(editingItem.value ? '更新成功' : '添加成功')
    showDialog.value = false
    loadNotices()
  } catch (error) {
    ElMessage.error(error.response?.data?.message || '操作失败')
  }
}

const handleDelete = async (row) => {
  try {
    await ElMessageBox.confirm('确定要删除该公告吗？', '提示', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    })
    await campusNoticeApi.delete(row.id)
    ElMessage.success('删除成功')
    loadNotices()
  } catch (error) {
    if (error !== 'cancel') {
      ElMessage.error('删除失败')
    }
  }
}

const handleEnable = async (row) => {
  try {
    await campusNoticeApi.enable(row.id)
    ElMessage.success('上架成功')
    loadNotices()
  } catch (error) {
    ElMessage.error('操作失败')
  }
}

const handleDisable = async (row) => {
  try {
    await campusNoticeApi.disable(row.id)
    ElMessage.success('下架成功')
    loadNotices()
  } catch (error) {
    ElMessage.error('操作失败')
  }
}

const handleImageSuccess = (response) => {
  if (response.code === 200) {
    form.imageUrl = response.data
    ElMessage.success('图片上传成功')
  } else {
    ElMessage.error('图片上传失败')
  }
}

const beforeImageUpload = (file) => {
  const isImage = file.type.startsWith('image/')
  const isLt5M = file.size / 1024 / 1024 < 5

  if (!isImage) {
    ElMessage.error('只能上传图片文件')
    return false
  }
  if (!isLt5M) {
    ElMessage.error('图片大小不能超过 5MB')
    return false
  }
  return true
}

const handleFileSuccess = (response) => {
  if (response.code === 200) {
    form.fileUrl = response.data
    ElMessage.success('文件上传成功')
  } else {
    ElMessage.error('文件上传失败')
  }
}

const beforeFileUpload = (file) => {
  const isLt10M = file.size / 1024 / 1024 < 10

  if (!isLt10M) {
    ElMessage.error('文件大小不能超过 10MB')
    return false
  }
  return true
}

onMounted(() => {
  loadNotices()
})
</script>

<style scoped>
.campus-notice-page {
  padding: 20px;
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}
</style>
