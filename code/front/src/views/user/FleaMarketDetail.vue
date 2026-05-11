<template>
  <div class="flea-market-detail-page">
    <el-card v-if="item" class="item-card">
      <div class="item-header">
        <h1>{{ item.itemName }}</h1>
        <div v-if="isMyItem" class="my-item-actions">
          <el-button size="small" @click="handleEdit">编辑</el-button>
          <el-button size="small" type="danger" @click="handleDelete">删除</el-button>
        </div>
      </div>
      <div class="item-images" v-if="getImageList(item.images).length > 0">
        <el-image
          v-for="(img, index) in getImageList(item.images)"
          :key="index"
          :src="img"
          fit="cover"
          :preview-src-list="getImageList(item.images)"
          :initial-index="index"
          style="width: 300px; height: 300px; margin-right: 10px; margin-bottom: 10px; border-radius: 4px; cursor: pointer;"
        />
      </div>
      <div class="item-price">¥{{ item.price }}</div>
      <div class="item-description">{{ item.description }}</div>
      <div class="item-contact" v-if="item.contact">
        <el-icon><Phone /></el-icon>
        联系方式：{{ item.contact }}
      </div>
      <div class="item-meta">
        <span>发布时间：{{ formatDateTime(item.createTime) }}</span>
        <div class="item-actions">
          <el-button 
            v-if="!isMyItem && userStore.isLogin && item.userId" 
            type="success" 
            size="small"
            @click="handleChatWithUser"
          >
            <el-icon><ChatLineRound /></el-icon>
            私聊
          </el-button>
        </div>
      </div>
    </el-card>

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
              v-if="userStore.isLogin" 
              size="small" 
              type="primary" 
              text 
              @click="handleReplyClick(comment)"
            >
              回复
            </el-button>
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
          <!-- 回复输入框 -->
          <div v-if="replyingTo === comment.id" class="reply-form">
            <MentionTextarea
              v-model="replyContent"
              :rows="2"
              :placeholder="`回复 ${comment.isAnonymous === 1 ? '匿名用户' : (comment.user?.nickname || '用户')}...`"
            />
            <div style="margin-top: 10px; margin-bottom: 10px;">
              <el-radio-group v-model="replyIsAnonymous">
                <el-radio :label="0">实名回复</el-radio>
                <el-radio :label="1">匿名回复</el-radio>
              </el-radio-group>
            </div>
            <div style="margin-top: 10px;">
              <el-button size="small" @click="handleCancelReply">取消</el-button>
              <el-button size="small" type="primary" @click="handleSubmitReply(comment)">发表回复</el-button>
            </div>
          </div>
          <!-- 子评论（回复）列表 -->
          <div v-if="comment.children && comment.children.length > 0" class="children-comments">
            <div v-for="child in comment.children" :key="child.id" class="child-comment-item">
              <div class="child-comment-content">
                <span v-if="child.isAnonymous !== 1 && child.user" class="child-comment-author">
                  {{ child.user.nickname || '用户' }}
                </span>
                <span v-else class="child-comment-author">匿名用户</span>
                <span>：</span>
                <span>{{ child.content }}</span>
              </div>
              <div class="child-comment-meta">
                <span>{{ formatDateTime(child.createTime) }}</span>
                <el-button 
                  v-if="userStore.isLogin" 
                  size="small" 
                  type="primary" 
                  text 
                  @click="handleReplyClick(comment, child)"
                >
                  回复
                </el-button>
                <el-button 
                  v-if="child.isAnonymous !== 1 && !isMyComment(child) && userStore.isLogin && child.userId" 
                  size="small" 
                  type="success" 
                  text 
                  @click="handleChatWithCommentUser(child)"
                >
                  私聊
                </el-button>
                <el-button 
                  v-if="isMyComment(child)" 
                  size="small" 
                  type="danger" 
                  text 
                  @click="handleDeleteComment(child)"
                >
                  删除
                </el-button>
              </div>
              <!-- 回复子评论的输入框 -->
              <div v-if="replyingTo === child.id" class="reply-form">
                <MentionTextarea
                  v-model="replyContent"
                  :rows="2"
                  :placeholder="`回复 ${child.isAnonymous === 1 ? '匿名用户' : (child.user?.nickname || '用户')}...`"
                />
                <div style="margin-top: 10px; margin-bottom: 10px;">
                  <el-radio-group v-model="replyIsAnonymous">
                    <el-radio :label="0">实名回复</el-radio>
                    <el-radio :label="1">匿名回复</el-radio>
                  </el-radio-group>
                </div>
                <div style="margin-top: 10px;">
                  <el-button size="small" @click="handleCancelReply">取消</el-button>
                  <el-button size="small" type="primary" @click="handleSubmitReply(comment, child)">发表回复</el-button>
                </div>
              </div>
            </div>
          </div>
        </div>
      </div>
    </el-card>
  </div>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { useUserStore } from '@/store/user'
import { fleaMarketApi, commentApi, chatApi } from '@/api'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Phone, ChatLineRound } from '@element-plus/icons-vue'
import MentionTextarea from '@/components/MentionTextarea.vue'

const route = useRoute()
const router = useRouter()
const userStore = useUserStore()
const item = ref(null)
const comments = ref([])
const commentContent = ref('')
const commentIsAnonymous = ref(0) // 0-实名，1-匿名
// 回复相关
const replyingTo = ref(null) // 正在回复的评论ID
const replyContent = ref('')
const replyIsAnonymous = ref(0) // 0-实名，1-匿名
const replyToParentId = ref(null) // 回复的父评论ID（用于回复子评论时）

const isMyItem = computed(() => {
  if (!item.value || !userStore.isLogin || !userStore.userInfo) return false
  return item.value.userId === userStore.userInfo.id
})

import { formatDateTime } from '@/utils/formatTime'

const getImageList = (images) => {
  if (!images) return []
  try {
    const imgList = typeof images === 'string' ? JSON.parse(images) : images
    return Array.isArray(imgList) ? imgList : []
  } catch {
    return []
  }
}

const loadItem = async () => {
  try {
    const res = await fleaMarketApi.getById(route.params.id)
    item.value = res.data
  } catch (error) {
    ElMessage.error('加载失败')
  }
}

const loadComments = async () => {
  try {
    const res = await commentApi.pageByRelated({
      relatedId: route.params.id,
      relatedType: 'flea_market',
      current: 1,
      size: 100
    })
    comments.value = res.data?.records || []
  } catch (error) {
    console.error('加载评论失败', error)
    comments.value = []
  }
}

const handleEdit = () => {
  router.push({ path: '/flea-market', query: { editId: item.value.id } })
}

const handleDelete = async () => {
  try {
    await ElMessageBox.confirm('确定要删除吗？', '确认删除', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    })
    await fleaMarketApi.delete(item.value.id)
    ElMessage.success('删除成功')
    router.push('/flea-market')
  } catch (error) {
    if (error !== 'cancel') {
      ElMessage.error('删除失败')
    }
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
      relatedType: 'flea_market',
      content: commentContent.value,
      isAnonymous: commentIsAnonymous.value
    })
    ElMessage.success('评论成功')
    commentContent.value = ''
    commentIsAnonymous.value = 0 // 重置为默认值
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

// 与发布者私聊
const handleChatWithUser = async () => {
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

// 与评论者私聊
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

// 点击回复按钮
const handleReplyClick = (parentComment, childComment = null) => {
  if (!userStore.isLogin) {
    ElMessage.warning('请先登录')
    return
  }
  // 如果回复的是子评论，设置父评论ID为顶级评论的ID，parentId为子评论的ID
  if (childComment) {
    replyingTo.value = childComment.id
    replyToParentId.value = parentComment.id
  } else {
    replyingTo.value = parentComment.id
    replyToParentId.value = null
  }
  replyContent.value = ''
  replyIsAnonymous.value = 0
}

// 取消回复
const handleCancelReply = () => {
  replyingTo.value = null
  replyContent.value = ''
  replyToParentId.value = null
}

// 提交回复
const handleSubmitReply = async (parentComment, childComment = null) => {
  if (!replyContent.value.trim()) {
    ElMessage.warning('请输入回复内容')
    return
  }
  try {
    // 确定parentId：如果回复的是子评论，parentId应该是顶级评论的ID；如果回复的是顶级评论，parentId就是顶级评论的ID
    const parentId = childComment ? parentComment.id : replyingTo.value
    
    await commentApi.add({
      relatedId: Number(route.params.id),
      relatedType: 'flea_market',
      parentId: parentId,
      content: replyContent.value,
      isAnonymous: replyIsAnonymous.value
    })
    ElMessage.success('回复成功')
    handleCancelReply()
    loadComments()
  } catch (error) {
    ElMessage.error('回复失败')
  }
}

onMounted(() => {
  loadItem()
  loadComments()
})
</script>

<style scoped>
.flea-market-detail-page {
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

.item-images {
  margin: 20px 0;
  display: flex;
  flex-wrap: wrap;
  gap: 10px;
}

.item-price {
  color: #f56c6c;
  font-size: 28px;
  font-weight: bold;
  margin: 20px 0;
}

.item-description {
  margin: 20px 0;
  line-height: 1.8;
  color: #606266;
}

.item-contact {
  margin: 20px 0;
  color: #909399;
}

.item-meta {
  margin-top: 20px;
  padding-top: 20px;
  border-top: 1px solid #e4e7ed;
  color: #909399;
  font-size: 14px;
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.item-actions {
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
  margin-bottom: 15px;
}

.comment-content {
  margin-bottom: 10px;
}

.comment-meta {
  display: flex;
  gap: 15px;
  font-size: 12px;
  color: #909399;
  align-items: center;
}

.reply-form {
  margin-top: 10px;
  padding: 10px;
  background: #fff;
  border-radius: 4px;
  border: 1px solid #e4e7ed;
}

.children-comments {
  margin-top: 15px;
  padding-left: 20px;
  border-left: 2px solid #e4e7ed;
}

.child-comment-item {
  margin-bottom: 10px;
  padding: 10px;
  background: #fff;
  border-radius: 4px;
}

.child-comment-content {
  margin-bottom: 5px;
  font-size: 14px;
}

.child-comment-author {
  font-weight: 500;
  color: #409eff;
}

.child-comment-meta {
  display: flex;
  gap: 10px;
  font-size: 12px;
  color: #909399;
  align-items: center;
}
</style>
