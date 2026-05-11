<template>
  <div class="group-activity-detail-page">
    <el-card v-if="item" class="item-card">
      <div class="item-header">
        <h1>{{ item.title }}</h1>
        <div>
          <el-tag :type="getCategoryTagType(item.category)">{{ getCategoryName(item.category) }}</el-tag>
          <el-tag v-if="item.status === 4" type="info" size="small">已隐藏</el-tag>
          <el-tag v-else-if="item.status === 2" type="warning" size="small">已满员</el-tag>
        </div>
      </div>
      <div class="item-description">{{ item.description }}</div>
      <div class="item-info">
        <p v-if="item.location">
          <el-icon><Location /></el-icon>
          地点：{{ item.location }}
        </p>
        <p v-if="item.activityTime">
          <el-icon><Clock /></el-icon>
          活动时间：{{ formatDateTime(item.activityTime) }}
        </p>
        <p>
          <el-icon><User /></el-icon>
          参与人数：{{ item.currentParticipants }}/{{ item.maxParticipants }}
        </p>
        <p v-if="item.contact">
          <el-icon><Phone /></el-icon>
          联系方式：{{ item.contact }}
        </p>
      </div>
      <div class="item-meta">
        <span>发布时间：{{ formatDateTime(item.createTime) }}</span>
        <div class="item-actions">
          <el-button 
            v-if="!isMyItem && userStore.isLogin && item.userId" 
            type="success" 
            @click="handleChat"
          >
            <el-icon><ChatLineRound /></el-icon>
            私聊
          </el-button>
          <el-button
            v-if="userStore.isLogin && item.userId !== userStore.userInfo?.id"
            type="primary"
            :disabled="item.status !== 1 || item.currentParticipants >= item.maxParticipants"
            @click="handleParticipate"
          >
            {{ item.currentParticipants >= item.maxParticipants ? '已满员' : '参与' }}
          </el-button>
          <div v-if="isMyItem" class="my-item-actions">
            <el-button size="small" @click="handleEdit">编辑</el-button>
            <el-button v-if="item.status === 4" size="small" @click="handleShow">展示</el-button>
            <el-button v-else size="small" @click="handleHide">隐藏</el-button>
            <el-button size="small" type="danger" @click="handleDelete">删除</el-button>
          </div>
        </div>
      </div>
    </el-card>

    <!-- 评论区域 -->
    <el-card class="comment-card">
      <template #header>
        <span>评论 ({{ comments.length }})</span>
      </template>
      <div class="comment-form">
        <MentionTextarea
          v-model="commentContent"
          :rows="3"
          placeholder="写下你的评论...（输入@符号可搜索并@用户）"
        />
        <div style="margin-top: 10px; margin-bottom: 10px;">
          <el-radio-group v-model="commentIsAnonymous">
            <el-radio :label="0">实名评论</el-radio>
            <el-radio :label="1">匿名评论</el-radio>
          </el-radio-group>
          <div style="color: #909399; font-size: 12px; margin-top: 5px;">
            选择匿名后，您的身份将被隐藏
          </div>
        </div>
        <el-button type="primary" style="margin-top: 10px" @click="handleComment">发表评论</el-button>
      </div>
      <div class="comment-list">
        <div v-for="comment in comments" :key="comment.id" class="comment-item">
          <div class="comment-content">{{ comment.content }}</div>
          <div class="comment-meta">
            <span>{{ comment.isAnonymous === 1 ? '匿名用户' : (comment.user?.nickname || '用户') }}</span>
            <span>{{ formatDateTime(comment.createTime) }}</span>
            <el-button 
              v-if="comment.isAnonymous !== 1 && !isMyComment(comment) && userStore.isLogin && comment.userId" 
              size="small" 
              type="success" 
              text 
              @click="handleChatWithCommentUser(comment)"
            >
              私聊
            </el-button>
            <el-button 
              v-if="isMyComment(comment)" 
              size="small" 
              type="danger" 
              text 
              @click="handleDeleteComment(comment)"
            >
              删除
            </el-button>
          </div>
        </div>
        <el-empty v-if="comments.length === 0" description="暂无评论" />
      </div>
    </el-card>
  </div>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { useUserStore } from '@/store/user'
import { groupActivityApi, commentApi, chatApi } from '@/api'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Location, Clock, User, Phone, ChatLineRound } from '@element-plus/icons-vue'
import { formatDateTime } from '@/utils/formatTime'
import MentionTextarea from '@/components/MentionTextarea.vue'

const route = useRoute()
const router = useRouter()
const userStore = useUserStore()
const item = ref(null)
const comments = ref([])
const commentContent = ref('')
const commentIsAnonymous = ref(0)

const isMyItem = computed(() => {
  if (!item.value || !userStore.isLogin || !userStore.userInfo) return false
  return item.value.userId === userStore.userInfo.id
})

const getCategoryName = (category) => {
  const map = { 1: '拼车', 2: '游戏组局', 3: '外出组局', 4: '其他' }
  return map[category] || '其他'
}

const getCategoryTagType = (category) => {
  const map = { 1: 'success', 2: 'warning', 3: 'info', 4: '' }
  return map[category] || ''
}

const loadItem = async () => {
  try {
    const res = await groupActivityApi.getById(route.params.id)
    item.value = res.data
    loadComments()
  } catch (error) {
    ElMessage.error('加载失败')
    router.back()
  }
}

const loadComments = async () => {
  try {
    const res = await commentApi.page({
      relatedId: route.params.id,
      relatedType: 'group_activity',
      current: 1,
      size: 100
    })
    comments.value = res.data?.records || []
  } catch (error) {
    console.error('加载评论失败', error)
    comments.value = []
  }
}

const handleComment = async () => {
  if (!userStore.isLogin) {
    ElMessage.warning('请先登录')
    return
  }
  if (!commentContent.value.trim()) {
    ElMessage.warning('请输入评论内容')
    return
  }
  try {
    await commentApi.add({
      relatedId: Number(route.params.id),
      relatedType: 'group_activity',
      content: commentContent.value,
      isAnonymous: commentIsAnonymous.value
    })
    ElMessage.success('评论成功')
    commentContent.value = ''
    commentIsAnonymous.value = 0
    loadComments()
  } catch (error) {
    ElMessage.error('评论失败')
  }
}

const isMyComment = (comment) => {
  if (!userStore.isLogin || !userStore.userInfo) return false
  return comment.userId === userStore.userInfo.id
}

const handleDeleteComment = async (comment) => {
  try {
    await ElMessageBox.confirm('确定要删除这条评论吗？', '确认删除', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    })
    await commentApi.delete(comment.id)
    ElMessage.success('删除成功')
    loadComments()
  } catch (error) {
    if (error !== 'cancel') {
      ElMessage.error('删除失败')
    }
  }
}

const handleChat = async () => {
  if (!userStore.isLogin) {
    ElMessage.warning('请先登录')
    return
  }
  if (!item.value || !item.value.userId) {
    ElMessage.warning('无法获取用户信息')
    return
  }
  try {
    const res = await chatApi.getOrCreateSession({ otherUserId: item.value.userId })
    router.push({ path: '/chat', query: { sessionId: res.data.id } })
  } catch (error) {
    ElMessage.error('打开私聊失败')
  }
}

const handleChatWithCommentUser = async (comment) => {
  if (!userStore.isLogin) {
    ElMessage.warning('请先登录')
    return
  }
  if (!comment || !comment.userId) {
    ElMessage.warning('无法获取用户信息')
    return
  }
  try {
    const res = await chatApi.getOrCreateSession({ otherUserId: comment.userId })
    router.push({ path: '/chat', query: { sessionId: res.data.id } })
  } catch (error) {
    ElMessage.error('打开私聊失败')
  }
}

const handleParticipate = async () => {
  if (!userStore.isLogin) {
    ElMessage.warning('请先登录')
    return
  }
  if (item.value.userId === userStore.userInfo?.id) {
    ElMessage.warning('不能参与自己发布的组局')
    return
  }
  try {
    await ElMessageBox.confirm('确定要参与该组局吗？', '提示', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'info'
    })
    await groupActivityApi.participate(item.value.id)
    ElMessage.success('参与成功')
    loadItem()
  } catch (error) {
    if (error !== 'cancel') {
      ElMessage.error(error.response?.data?.message || error.message || '参与失败')
    }
  }
}

const handleEdit = () => {
  router.push({ path: '/group-activity', query: { editId: item.value.id } })
}

const handleDelete = async () => {
  try {
    await ElMessageBox.confirm('确定要删除吗？', '确认删除', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    })
    await groupActivityApi.delete(item.value.id)
    ElMessage.success('删除成功')
    router.push('/group-activity')
  } catch (error) {
    if (error !== 'cancel') {
      ElMessage.error('删除失败')
    }
  }
}

const handleHide = async () => {
  try {
    await ElMessageBox.confirm('确定要隐藏该组局吗？', '提示', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    })
    await groupActivityApi.hide(item.value.id)
    ElMessage.success('已隐藏')
    loadItem()
  } catch (error) {
    if (error !== 'cancel') {
      ElMessage.error('操作失败')
    }
  }
}

const handleShow = async () => {
  try {
    await groupActivityApi.show(item.value.id)
    ElMessage.success('已展示')
    loadItem()
  } catch (error) {
    ElMessage.error('操作失败')
  }
}

onMounted(() => {
  loadItem()
})
</script>

<style scoped>
.group-activity-detail-page {
  padding: 20px 0;
}

.item-card {
  margin-bottom: 20px;
}

.item-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 20px;
}

.item-header h1 {
  margin: 0;
  font-size: 24px;
}

.item-description {
  margin: 20px 0;
  line-height: 1.8;
  color: #606266;
  white-space: pre-wrap;
}

.item-info {
  margin: 20px 0;
}

.item-info p {
  margin: 10px 0;
  color: #606266;
  display: flex;
  align-items: center;
  gap: 5px;
}

.item-meta {
  margin-top: 20px;
  padding-top: 20px;
  border-top: 1px solid #e4e7ed;
  display: flex;
  justify-content: space-between;
  align-items: center;
  color: #909399;
  font-size: 14px;
}

.item-actions {
  display: flex;
  gap: 10px;
  align-items: center;
}

.my-item-actions {
  display: flex;
  gap: 10px;
}

.comment-card {
  margin-top: 20px;
}

.comment-form {
  margin-bottom: 20px;
}

.comment-list {
  display: flex;
  flex-direction: column;
  gap: 15px;
}

.comment-item {
  padding: 15px;
  background: #f5f7fa;
  border-radius: 4px;
}

.comment-content {
  margin-bottom: 10px;
}

.comment-meta {
  display: flex;
  gap: 15px;
  font-size: 12px;
  color: #909399;
}
</style>
