<template>
  <div class="sections-page">
    <el-card>
      <template #header>
        <div class="card-header">
          <span>板块管理</span>
          <el-button type="primary" @click="handleAdd">新增板块</el-button>
        </div>
      </template>
      <el-table :data="sections" v-loading="loading" border>
        <el-table-column prop="id" label="ID" width="80" />
        <el-table-column prop="name" label="板块名称" width="150" />
        <el-table-column prop="description" label="描述" />
        <el-table-column prop="type" label="类型" width="100">
          <template #default="{ row }">
            <el-tag v-if="row.type === 1">普通板块</el-tag>
            <el-tag v-else-if="row.type === 2 && row.isAnonymous === 1" type="warning">表白墙</el-tag>
            <el-tag v-else-if="row.type === 2 && row.isAnonymous === 0" type="success">讨论贴</el-tag>
            <el-tag v-else type="warning">表白墙/讨论贴</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="isAnonymous" label="强制匿名" width="100">
          <template #default="{ row }">
            <el-tag v-if="row.isAnonymous === 1" type="warning">是</el-tag>
            <el-tag v-else type="info">否</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="isEnabled" label="状态" width="100">
          <template #default="{ row }">
            <el-tag v-if="row.isEnabled === 1" type="success">启用</el-tag>
            <el-tag v-else type="danger">禁用</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="postCount" label="帖子数" width="100" />
        <el-table-column label="操作" width="200">
          <template #default="{ row }">
            <el-button size="small" @click="handleEdit(row)">编辑</el-button>
            <el-button size="small" type="danger" @click="handleDelete(row)">删除</el-button>
          </template>
        </el-table-column>
        <template #empty>
          <el-empty description="暂无板块数据" />
        </template>
      </el-table>
    </el-card>

    <!-- 新增/编辑对话框 -->
    <el-dialog v-model="dialogVisible" :title="dialogTitle" width="500px">
      <el-form :model="form" label-width="100px">
        <el-form-item label="板块名称">
          <el-input v-model="form.name" />
        </el-form-item>
        <el-form-item label="描述">
          <el-input v-model="form.description" type="textarea" />
        </el-form-item>
        <el-form-item label="类型">
          <el-radio-group v-model="form.type">
            <el-radio :label="1">普通板块</el-radio>
            <el-radio :label="2">表白墙/讨论贴</el-radio>
          </el-radio-group>
        </el-form-item>
        <el-form-item label="是否强制匿名" v-if="form.type === 2">
          <el-switch v-model="form.isAnonymous" :active-value="1" :inactive-value="0" />
          <div style="color: #909399; font-size: 12px; margin-top: 5px;">
            开启后，该板块所有帖子将强制匿名发布，用户无法选择实名。关闭后，用户可以选择实名或匿名（讨论贴模式）
          </div>
        </el-form-item>
        <el-form-item label="是否启用">
          <el-switch v-model="form.isEnabled" :active-value="1" :inactive-value="0" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" @click="handleSubmit">确定</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { sectionApi } from '@/api'
import { ElMessage, ElMessageBox } from 'element-plus'

const sections = ref([])
const loading = ref(false)
const dialogVisible = ref(false)
const dialogTitle = ref('新增板块')
const form = ref({
  id: null,
  name: '',
  description: '',
  type: 1,
  isAnonymous: 0,
  isEnabled: 1
})

const loadSections = async () => {
  loading.value = true
  try {
    const res = await sectionApi.list({ current: 1, size: 100 })
    sections.value = res.data?.records || []
  } catch (error) {
    ElMessage.error('加载板块列表失败')
    sections.value = []
  } finally {
    loading.value = false
  }
}

const handleAdd = () => {
  form.value = {
    id: null,
    name: '',
    description: '',
    type: 1,
    isAnonymous: 0,
    isEnabled: 1
  }
  dialogTitle.value = '新增板块'
  dialogVisible.value = true
}

const handleEdit = (row) => {
  form.value = { ...row }
  dialogTitle.value = '编辑板块'
  dialogVisible.value = true
}

const handleSubmit = async () => {
  try {
    if (form.value.id) {
      await sectionApi.update(form.value)
      ElMessage.success('修改成功')
    } else {
      await sectionApi.add(form.value)
      ElMessage.success('添加成功')
    }
    dialogVisible.value = false
    loadSections()
  } catch (error) {
    ElMessage.error('操作失败')
  }
}

const handleDelete = async (row) => {
  try {
    await ElMessageBox.confirm('确定要删除该板块吗？', '提示', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    })
    await sectionApi.delete(row.id)
    ElMessage.success('删除成功')
    loadSections()
  } catch (error) {
    // 用户取消
  }
}

onMounted(() => {
  loadSections()
})
</script>

<style scoped>
.sections-page {
  padding: 20px;
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}
</style>
