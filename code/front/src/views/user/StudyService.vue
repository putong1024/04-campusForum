<template>
  <div class="study-service-page">
      <div class="action-bar">
        <el-select v-model="selectedType" placeholder="选择类型" style="width: 150px" @change="loadItems">
          <el-option label="全部" value="" />
          <el-option label="资料分享" :value="1" />
          <el-option label="答疑专区" :value="2" />
          <el-option label="经验分享" :value="3" />
        </el-select>
        <el-button type="primary" @click="showPublishDialog = true">发布内容</el-button>
      </div>
      <div v-loading="loading">
        <el-row :gutter="20" v-if="items && items.length > 0">
          <el-col v-for="item in items" :key="item.id" :span="6">
            <el-card class="item-card" @click.stop="viewDetail(item)">
              <div class="item-image" @click.stop="viewDetail(item)">
                <el-image
                  v-if="getFirstImage(item.images)"
                  :src="getFirstImage(item.images)"
                  fit="cover"
                  :preview-src-list="getImageList(item.images)"
                  :lazy="true"
                  style="width: 100%; height: 200px"
                />
                <div v-else class="no-image">暂无图片</div>
              </div>
              <div class="item-info">
                <div class="item-header">
                  <h4>{{ item.title }}</h4>
                  <el-tag :type="getTypeTagType(item.type)" size="small">{{ getTypeName(item.type) }}</el-tag>
                </div>
                <p class="item-category" v-if="item.category">分类：{{ item.category }}</p>
                <p class="item-content">{{ item.content }}</p>
                <div class="item-footer">
                  <div class="item-stats">
                    <span>浏览 {{ item.viewCount }}</span>
                    <span>点赞 {{ item.likeCount }}</span>
                    <span v-if="item.type === 1">下载 {{ item.downloadCount }}</span>
                  </div>
                  <span class="item-time">{{ formatDateTime(item.createTime) }}</span>
                  <div v-if="isMyItem(item)" class="item-actions" @click.stop>
                    <el-button size="small" @click="handleEdit(item)">编辑</el-button>
                    <el-button v-if="item.status === 1" size="small" @click="handleHide(item)">隐藏</el-button>
                    <el-button v-else-if="item.status === 2" size="small" @click="handleShow(item)">展示</el-button>
                    <el-button size="small" type="danger" @click="handleDelete(item)">删除</el-button>
                  </div>
                </div>
              </div>
            </el-card>
          </el-col>
        </el-row>
        <el-empty v-else-if="!loading" description="暂无学习服务内容" />
      </div>
      <el-pagination
        v-model:current-page="current"
        v-model:page-size="size"
        :total="total"
        @current-change="loadItems"
        style="margin-top: 20px; justify-content: center"
      />

      <!-- 编辑对话框 -->
      <el-dialog v-model="showEditDialog" :title="editingItem ? '编辑学习服务' : '发布学习服务'" width="700px">
        <el-form :model="form" label-width="100px">
          <el-form-item label="类型" required>
            <el-select v-model="form.type" placeholder="选择类型" style="width: 100%">
              <el-option label="资料分享" :value="1" />
              <el-option label="答疑专区" :value="2" />
              <el-option label="经验分享" :value="3" />
            </el-select>
          </el-form-item>
          <el-form-item label="标题" required>
            <el-input v-model="form.title" />
          </el-form-item>
          <el-form-item label="分类">
            <el-input v-model="form.category" placeholder="如：课件、复习资料、选课经验等" />
          </el-form-item>
          <el-form-item label="内容">
            <el-input v-model="form.content" type="textarea" :rows="6" />
          </el-form-item>
          <el-form-item label="图片/视频">
            <image-upload v-model="form.images" :max-count="9" />
            <div style="margin-top: 10px; color: #909399; font-size: 12px;">
              支持上传图片和视频，最多9个文件
            </div>
          </el-form-item>
          <el-form-item label="文件">
            <file-upload v-model="form.files" :max-count="10" />
            <div style="margin-top: 10px; color: #909399; font-size: 12px;">
              支持上传文档、PDF、压缩包等文件，最多10个文件
            </div>
          </el-form-item>
        </el-form>
        <template #footer>
          <el-button @click="showEditDialog = false">取消</el-button>
          <el-button type="primary" @click="handleUpdate">保存</el-button>
        </template>
      </el-dialog>

      <!-- 发布对话框 -->
      <el-dialog v-model="showPublishDialog" title="发布学习服务" width="700px">
        <el-form :model="form" label-width="100px">
          <el-form-item label="类型" required>
            <el-select v-model="form.type" placeholder="选择类型" style="width: 100%">
              <el-option label="资料分享" :value="1" />
              <el-option label="答疑专区" :value="2" />
              <el-option label="经验分享" :value="3" />
            </el-select>
          </el-form-item>
          <el-form-item label="标题" required>
            <el-input v-model="form.title" />
          </el-form-item>
          <el-form-item label="分类">
            <el-input v-model="form.category" placeholder="如：课件、复习资料、选课经验等" />
          </el-form-item>
          <el-form-item label="内容">
            <el-input v-model="form.content" type="textarea" :rows="6" />
          </el-form-item>
          <el-form-item label="图片/视频">
            <image-upload v-model="form.images" :max-count="9" />
            <div style="margin-top: 10px; color: #909399; font-size: 12px;">
              支持上传图片和视频，最多9个文件
            </div>
          </el-form-item>
          <el-form-item label="文件">
            <file-upload v-model="form.files" :max-count="10" />
            <div style="margin-top: 10px; color: #909399; font-size: 12px;">
              支持上传文档、PDF、压缩包等文件，最多10个文件
            </div>
          </el-form-item>
        </el-form>
        <template #footer>
          <el-button @click="showPublishDialog = false">取消</el-button>
          <el-button type="primary" @click="handlePublish">发布</el-button>
        </template>
      </el-dialog>
    </div>
</template>

<script setup>
import { ref, reactive, onMounted, watch } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { useUserStore } from '@/store/user'
import { studyServiceApi } from '@/api'
import { ElMessage, ElMessageBox } from 'element-plus'
import ImageUpload from '@/components/ImageUpload.vue'
import FileUpload from '@/components/FileUpload.vue'

const route = useRoute()
const router = useRouter()

const userStore = useUserStore()
const selectedType = ref('')
const items = ref([])
const current = ref(1)
const size = ref(10)
const total = ref(0)
const showPublishDialog = ref(false)
const showEditDialog = ref(false)
const editingItem = ref(null)
const loading = ref(false)

const form = reactive({
  type: 1,
  title: '',
  category: '',
  content: '',
  images: [],
  files: []
})

const getTypeName = (type) => {
  const map = { 1: '资料分享', 2: '答疑专区', 3: '经验分享' }
  return map[type] || '未知'
}

const getTypeTagType = (type) => {
  const map = { 1: 'success', 2: 'warning', 3: 'info' }
  return map[type] || ''
}

import { formatDateTime } from '@/utils/formatTime'

const loadItems = async () => {
  loading.value = true
  try {
    const res = await studyServiceApi.page({
      current: current.value,
      size: size.value,
      type: selectedType.value || null
    })
    items.value = res.data?.records || []
    total.value = res.data?.total || 0
  } catch (error) {
    ElMessage.error('加载失败')
    items.value = []
    total.value = 0
  } finally {
    loading.value = false
  }
}

const getFirstImage = (images) => {
  if (!images) return null
  try {
    const imgList = typeof images === 'string' ? JSON.parse(images) : images
    return imgList && imgList.length > 0 ? imgList[0] : null
  } catch {
    return null
  }
}

const getImageList = (images) => {
  if (!images) return []
  try {
    const imgList = typeof images === 'string' ? JSON.parse(images) : images
    return Array.isArray(imgList) ? imgList : []
  } catch {
    return []
  }
}

const isMyItem = (item) => {
  if (!userStore.isLogin || !userStore.userInfo) return false
  return item.userId === userStore.userInfo.id
}

const handlePublish = async () => {
  if (!form.title) {
    ElMessage.warning('请填写标题')
    return
  }
  try {
    const publishData = {
      ...form,
      images: form.images && form.images.length > 0 ? JSON.stringify(form.images) : null,
      files: form.files && form.files.length > 0 ? JSON.stringify(form.files) : null
    }
    await studyServiceApi.publish(publishData)
    ElMessage.success('发布成功')
    showPublishDialog.value = false
    Object.assign(form, { type: 1, title: '', category: '', content: '', images: [], files: [] })
    loadItems()
  } catch (error) {
    ElMessage.error('发布失败')
  }
}

const handleEdit = (item) => {
  editingItem.value = item
  Object.assign(form, {
    type: item.type,
    title: item.title,
    category: item.category || '',
    content: item.content || '',
    images: item.images ? (typeof item.images === 'string' ? JSON.parse(item.images) : item.images) : [],
    files: item.files ? (typeof item.files === 'string' ? JSON.parse(item.files) : item.files) : []
  })
  showEditDialog.value = true
}

const handleUpdate = async () => {
  if (!form.title) {
    ElMessage.warning('请填写标题')
    return
  }
  try {
    const updateData = {
      id: editingItem.value.id,
      ...form,
      images: form.images && form.images.length > 0 ? JSON.stringify(form.images) : null,
      files: form.files && form.files.length > 0 ? JSON.stringify(form.files) : null
    }
    await studyServiceApi.update(updateData)
    ElMessage.success('更新成功')
    showEditDialog.value = false
    editingItem.value = null
    Object.assign(form, { type: 1, title: '', category: '', content: '', images: [], files: [] })
    loadItems()
  } catch (error) {
    ElMessage.error('更新失败')
  }
}

const handleHide = async (item) => {
  try {
    await studyServiceApi.hide(item.id)
    ElMessage.success('已隐藏')
    loadItems()
  } catch (error) {
    ElMessage.error('操作失败')
  }
}

const handleShow = async (item) => {
  try {
    await studyServiceApi.show(item.id)
    ElMessage.success('已展示')
    loadItems()
  } catch (error) {
    ElMessage.error('操作失败')
  }
}

const handleDelete = async (item) => {
  try {
    await ElMessageBox.confirm('确定要删除吗？', '确认删除', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    })
    await studyServiceApi.delete(item.id)
    ElMessage.success('删除成功')
    loadItems()
  } catch (error) {
    if (error !== 'cancel') {
      ElMessage.error('删除失败')
    }
  }
}

const viewDetail = (item) => {
  router.push(`/study-service/${item.id}`)
}

onMounted(() => {
  if (!userStore.isLogin) {
    ElMessage.warning('请先登录')
    return
  }
  loadItems()
})

// 监听路由变化，确保切换页面时重新加载数据
watch(() => route.path, (newPath) => {
  if (newPath === '/study-service') {
    current.value = 1
    selectedType.value = ''
    loadItems()
  }
})
</script>

<style scoped>
.study-service-page {
  padding: 20px 0;
  width: 100%;
  box-sizing: border-box;
}

.action-bar {
  display: flex;
  justify-content: space-between;
  margin-bottom: 20px;
  flex-wrap: wrap;
  gap: 10px;
}

.item-card {
  cursor: pointer;
  margin-bottom: 20px;
  transition: box-shadow 0.3s;
  height: 100%;
  display: flex;
  flex-direction: column;
}

.item-card:hover {
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.15);
}

.item-image {
  margin-bottom: 10px;
}

.item-image :deep(.el-image__inner) {
  object-position: center;
}

.no-image {
  width: 100%;
  height: 200px;
  background: #f5f7fa;
  display: flex;
  align-items: center;
  justify-content: center;
  color: #909399;
}

.item-info {
  flex: 1;
  display: flex;
  flex-direction: column;
}

.item-info h4 {
  margin: 10px 0 5px 0;
  font-size: 16px;
  color: #303133;
  overflow: hidden;
  text-overflow: ellipsis;
  display: -webkit-box;
  -webkit-line-clamp: 1;
  -webkit-box-orient: vertical;
}

.item-header {
  display: flex;
  justify-content: space-between;
  align-items: flex-start;
  gap: 8px;
  margin-bottom: 8px;
}

.item-category {
  color: #909399;
  font-size: 12px;
  margin-bottom: 8px;
}

.item-content {
  color: #909399;
  font-size: 12px;
  margin-bottom: 10px;
  overflow: hidden;
  text-overflow: ellipsis;
  display: -webkit-box;
  -webkit-line-clamp: 2;
  -webkit-box-orient: vertical;
  flex: 1;
}

.item-footer {
  display: flex;
  flex-direction: column;
  gap: 8px;
  padding-top: 10px;
  border-top: 1px solid #f0f0f0;
  margin-top: auto;
}

.item-stats {
  display: flex;
  gap: 10px;
  font-size: 12px;
  color: #909399;
  flex-wrap: wrap;
}

.item-time {
  font-size: 12px;
  color: #909399;
}

.item-actions {
  display: flex;
  gap: 5px;
  flex-wrap: wrap;
  margin-top: 8px;
}

@media (max-width: 1200px) {
  .study-service-page :deep(.el-col) {
    width: 25% !important;
  }
}

@media (max-width: 992px) {
  .study-service-page :deep(.el-col) {
    width: 33.333% !important;
  }
}

@media (max-width: 768px) {
  .study-service-page {
    padding: 10px;
  }
  
  .action-bar {
    flex-direction: column;
  }
  
  .study-service-page :deep(.el-col) {
    width: 50% !important;
  }
}

@media (max-width: 576px) {
  .study-service-page :deep(.el-col) {
    width: 100% !important;
  }
}
</style>
