<template>
  <div class="comments-page">
    <el-card>
      <template #header>
        <span>评论管理</span>
      </template>
      <el-table :data="comments" v-loading="loading" border>
        <el-table-column prop="id" label="ID" width="80" />
        <el-table-column prop="postId" label="帖子ID" width="100">
          <template #default="{ row }">
            {{ row.postId || (row.relatedType === 'post' ? row.relatedId : '-') }}
          </template>
        </el-table-column>
        <el-table-column prop="content" label="内容" />
        <el-table-column prop="isAnonymous" label="是否匿名" width="100">
          <template #default="{ row }">
            <el-tag v-if="row.isAnonymous === 1">匿名</el-tag>
            <el-tag v-else type="info">实名</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="likeCount" label="点赞数" width="100" />
        <el-table-column prop="createTime" label="评论时间" width="180">
          <template #default="{ row }">
            {{ formatDateTime(row.createTime) }}
          </template>
        </el-table-column>
        <el-table-column label="操作" width="200">
          <template #default="{ row }">
            <el-button size="small" type="primary" @click="handleView(row)" :disabled="!getPostId(row)">查看</el-button>
            <el-button size="small" type="danger" @click="handleDelete(row)">删除</el-button>
          </template>
        </el-table-column>
        <template #empty>
          <el-empty description="暂无评论数据" />
        </template>
      </el-table>
      <el-pagination
        v-model:current-page="current"
        v-model:page-size="size"
        :total="total"
        @current-change="loadComments"
        style="margin-top: 20px; justify-content: center"
      />
    </el-card>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { commentApi } from '@/api'
import { ElMessage, ElMessageBox } from 'element-plus'
import { formatDateTime } from '@/utils/formatTime'

const router = useRouter()

const comments = ref([])
const loading = ref(false)
const current = ref(1)
const size = ref(10)
const total = ref(0)

const loadComments = async () => {
  loading.value = true
  try {
    const res = await commentApi.list({
      current: current.value,
      size: size.value
    })
    comments.value = res.data?.records || []
    total.value = res.data?.total || 0
  } catch (error) {
    ElMessage.error('加载评论列表失败')
    comments.value = []
    total.value = 0
  } finally {
    loading.value = false
  }
}

const handleDelete = async (row) => {
  try {
    await ElMessageBox.confirm('确定要删除该评论吗？', '提示', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    })
    await commentApi.delete(row.id)
    ElMessage.success('删除成功')
    loadComments()
  } catch (error) {
    // 用户取消
  }
}

const getPostId = (row) => {
  return row.postId || (row.relatedType === 'post' ? row.relatedId : null)
}

const handleView = (row) => {
  const postId = getPostId(row)
  if (postId) {
    router.push(`/post/${postId}`)
  }
}

onMounted(() => {
  loadComments()
})
</script>

<style scoped>
.comments-page {
  padding: 20px;
}
</style>
