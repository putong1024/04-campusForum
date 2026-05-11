<template>
  <div class="posts-page">
    <el-card>
      <template #header>
        <div class="card-header">
          <span>帖子管理</span>
        </div>
      </template>
      <el-table :data="posts" v-loading="loading" border>
        <el-table-column prop="id" label="ID" width="80" />
        <el-table-column prop="title" label="标题" width="200" />
        <el-table-column prop="sectionId" label="板块ID" width="100" />
        <el-table-column prop="status" label="状态" width="100">
          <template #default="{ row }">
            <el-tag v-if="row.status === 0" type="info">待审核</el-tag>
            <el-tag v-else-if="row.status === 1" type="success">正常</el-tag>
            <el-tag v-else-if="row.status === 2" type="warning">下架</el-tag>
            <el-tag v-else type="danger">删除</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="auditStatus" label="审核状态" width="100">
          <template #default="{ row }">
            <el-tag v-if="row.auditStatus === 0" type="info">待审核</el-tag>
            <el-tag v-else-if="row.auditStatus === 1" type="success">通过</el-tag>
            <el-tag v-else type="danger">拒绝</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="viewCount" label="浏览量" width="100" />
        <el-table-column prop="createTime" label="发布时间" width="180">
          <template #default="{ row }">
            {{ formatDateTime(row.createTime) }}
          </template>
        </el-table-column>
        <el-table-column label="操作" width="300">
          <template #default="{ row }">
            <el-button v-if="row.auditStatus === 0" size="small" type="success" @click="handleAudit(row, 1)">
              通过
            </el-button>
            <el-button v-if="row.auditStatus === 0" size="small" type="danger" @click="handleAudit(row, 2)">
              拒绝
            </el-button>
            <el-button size="small" @click="handleView(row)">查看</el-button>
            <el-button size="small" type="danger" @click="handleDelete(row)">删除</el-button>
          </template>
        </el-table-column>
        <template #empty>
          <el-empty description="暂无帖子数据" />
        </template>
      </el-table>
      <el-pagination
        v-model:current-page="current"
        v-model:page-size="size"
        :total="total"
        @current-change="loadPosts"
        style="margin-top: 20px; justify-content: center"
      />
    </el-card>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { postApi } from '@/api'
import { ElMessage, ElMessageBox } from 'element-plus'
import { formatDateTime } from '@/utils/formatTime'

const posts = ref([])
const loading = ref(false)
const current = ref(1)
const size = ref(10)
const total = ref(0)

const loadPosts = async () => {
  loading.value = true
  try {
    const res = await postApi.list({
      current: current.value,
      size: size.value
    })
    posts.value = res.data?.records || []
    total.value = res.data?.total || 0
  } catch (error) {
    ElMessage.error('加载帖子列表失败')
    posts.value = []
    total.value = 0
  } finally {
    loading.value = false
  }
}

const handleAudit = async (row, status) => {
  try {
    await postApi.audit({
      id: row.id,
      auditStatus: status,
      auditReason: status === 2 ? '审核不通过' : ''
    })
    ElMessage.success('审核完成')
    loadPosts()
  } catch (error) {
    ElMessage.error('操作失败')
  }
}

const handleView = (row) => {
  window.open(`/post/${row.id}`, '_blank')
}

const handleDelete = async (row) => {
  try {
    await ElMessageBox.confirm('确定要删除该帖子吗？', '提示', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    })
    await postApi.delete(row.id)
    ElMessage.success('删除成功')
    loadPosts()
  } catch (error) {
    if (error !== 'cancel') {
      ElMessage.error('删除失败')
    }
  }
}

onMounted(() => {
  loadPosts()
})
</script>

<style scoped>
.posts-page {
  padding: 20px;
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}
</style>
