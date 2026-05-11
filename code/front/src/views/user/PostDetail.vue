<template>
  <div class="post-detail-page">
      <el-card v-if="post" class="post-card">
        <!-- 未审核通过提示 -->
        <el-alert
          v-if="!isPostApproved && isMyPost"
          :title="getPostStatusText()"
          :type="post.auditStatus === 0 ? 'info' : 'warning'"
          :closable="false"
          style="margin-bottom: 20px"
        >
          <template v-if="post.auditReason">
            <div style="margin-top: 10px; font-size: 14px;">
              <strong>审核原因：</strong>{{ post.auditReason }}
            </div>
          </template>
        </el-alert>
        <div class="post-header">
          <h1>{{ post.title }}</h1>
          <div class="post-meta">
            <span>{{ post.isAnonymous ? '匿名' : '用户' }}</span>
            <span>{{ formatDateTime(post.createTime) }}</span>
            <span>浏览 {{ post.viewCount }}</span>
            <span>评论 {{ post.commentCount }}</span>
            <span>点赞 {{ post.likeCount }}</span>
          </div>
        </div>
        <div class="post-content" v-html="post.content"></div>
        <div v-if="getImageList(post.images).length > 0" class="post-images">
          <el-image
            v-for="(img, index) in getImageList(post.images)"
            :key="index"
            :src="img"
            fit="cover"
            :preview-src-list="getImageList(post.images)"
            :initial-index="index"
            style="width: 200px; height: 200px; margin-right: 10px; margin-bottom: 10px; border-radius: 4px; cursor: pointer;"
          />
        </div>
        <div class="post-actions">
          <el-button :type="isLiked ? 'primary' : 'default'" @click="handleLike">
            <el-icon><Star /></el-icon>
            点赞 {{ post.likeCount }}
          </el-button>
          <el-button 
            v-if="!post.isAnonymous && !isMyPost && userStore.isLogin && post.userId"
            :type="isFollowing ? 'success' : 'default'" 
            @click="handleFollow"
          >
            <el-icon><UserFilled /></el-icon>
            {{ isFollowing ? '已关注' : '关注' }}
          </el-button>
          <el-button :type="isFavorited ? 'warning' : 'default'" @click="handleFavorite">
            <el-icon><StarFilled /></el-icon>
            收藏
          </el-button>
          <el-button 
            v-if="!post.isAnonymous && !isMyPost && userStore.isLogin" 
            type="success" 
            @click="handleChatWithPostUser"
          >
            <el-icon><ChatLineRound /></el-icon>
            私聊
          </el-button>
          <div v-if="isMyPost" class="my-post-actions">
            <el-button size="small" @click="handleEdit">编辑</el-button>
            <el-button v-if="post.status === 1" size="small" @click="handleHide">隐藏</el-button>
            <el-button v-else-if="post.status === 2" size="small" @click="handleShow">展示</el-button>
            <el-button size="small" type="danger" @click="handleDelete">删除</el-button>
          </div>
        </div>
      </el-card>

      <el-card v-if="isPostApproved" class="comment-card">
        <template #header>
          <span>评论 ({{ comments.length }})</span>
        </template>
        <div class="comment-form">
          <MentionTextarea
            v-model="commentContent"
            :rows="3"
            placeholder="写下你的评论...（输入@符号可搜索并@用户）"
          />
          <div style="color: #909399; font-size: 12px; margin-top: 5px;">
            提示：输入@符号可搜索并@其他用户，被@的用户会收到提醒
          </div>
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
import { ref, computed, onMounted, nextTick } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { useUserStore } from '@/store/user'
import { postApi, commentApi, postLikeApi, postFavoriteApi, sectionApi, chatApi, userFollowApi } from '@/api'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Star, StarFilled, ChatLineRound, UserFilled } from '@element-plus/icons-vue'
import MentionTextarea from '@/components/MentionTextarea.vue'

const route = useRoute()
const router = useRouter()
const userStore = useUserStore()
const post = ref(null)
const comments = ref([])
const commentContent = ref('')
const commentIsAnonymous = ref(0) // 0-实名，1-匿名
const isLiked = ref(false)
const isFavorited = ref(false)
const isFollowing = ref(false)
const sections = ref([])
// 回复相关
const replyingTo = ref(null) // 正在回复的评论ID
const replyContent = ref('')
const replyIsAnonymous = ref(0) // 0-实名，1-匿名
const replyToParentId = ref(null) // 回复的父评论ID（用于回复子评论时）

// 是否为表白墙板块
const isConfessionWall = computed(() => {
  if (!post.value || !sections.value.length) return false
  const section = sections.value.find(s => s.id === post.value.sectionId)
  return section?.type === 2
})

// 是否是我的帖子（匿名帖子也记录userId，所以可以判断）
const isMyPost = computed(() => {
  if (!post.value || !userStore.isLogin || !userStore.userInfo) return false
  return post.value.userId === userStore.userInfo.id
})

// 帖子是否已审核通过
const isPostApproved = computed(() => {
  if (!post.value) return false
  return post.value.status === 1 && post.value.auditStatus === 1
})

// 获取帖子状态文本
const getPostStatusText = () => {
  if (!post.value) return ''
  if (post.value.auditStatus === 0) {
    return '您的帖子正在审核中，审核通过后其他人才能看到'
  } else if (post.value.auditStatus === 2) {
    return '您的帖子未通过审核，其他人无法看到'
  }
  return ''
}

import { formatDateTime } from '@/utils/formatTime'

// 获取图片列表
const getImageList = (images) => {
  if (!images) return []
  try {
    const imgList = typeof images === 'string' ? JSON.parse(images) : images
    return Array.isArray(imgList) ? imgList : []
  } catch {
    return []
  }
}

const loadSections = async () => {
  try {
    const res = await sectionApi.getEnabled()
    sections.value = res.data || []
  } catch (error) {
    console.error('加载板块列表失败', error)
  }
}

const loadPost = async () => {
  try {
    const res = await postApi.getById(route.params.id)
    post.value = res.data
  } catch (error) {
    ElMessage.error('加载帖子失败')
  }
}

const loadComments = async () => {
  try {
    const res = await commentApi.page({
      postId: route.params.id,
      current: 1,
      size: 100
    })
    comments.value = res.data.records
  } catch (error) {
    console.error('加载评论失败', error)
  }
}

const handleLike = async () => {
  if (!userStore.isLogin) {
    ElMessage.warning('请先登录')
    return
  }
  // 未审核通过的帖子不能点赞
  if (!isPostApproved.value) {
    ElMessage.warning('帖子未通过审核，无法点赞')
    return
  }
  try {
    const res = await postLikeApi.toggle(route.params.id)
    isLiked.value = res.data
    if (post.value) {
      post.value.likeCount += isLiked.value ? 1 : -1
    }
  } catch (error) {
    ElMessage.error('操作失败')
  }
}

const handleFavorite = async () => {
  if (!userStore.isLogin) {
    ElMessage.warning('请先登录')
    return
  }
  // 未审核通过的帖子不能收藏
  if (!isPostApproved.value) {
    ElMessage.warning('帖子未通过审核，无法收藏')
    return
  }
  try {
    const res = await postFavoriteApi.toggle(route.params.id)
    isFavorited.value = res.data
    ElMessage.success(isFavorited.value ? '收藏成功' : '取消收藏')
  } catch (error) {
    ElMessage.error('操作失败')
  }
}

const handleFollow = async () => {
  if (!userStore.isLogin) {
    ElMessage.warning('请先登录')
    return
  }
  if (!post.value || !post.value.userId) {
    ElMessage.warning('无法获取用户信息')
    return
  }
  try {
    const res = await userFollowApi.toggle(post.value.userId)
    isFollowing.value = res.data
    ElMessage.success(isFollowing.value ? '关注成功' : '取消关注')
  } catch (error) {
    ElMessage.error(error.message || '操作失败')
  }
}

const handleComment = async () => {
  if (!userStore.isLogin) {
    ElMessage.warning('请先登录')
    return
  }
  // 未审核通过的帖子不能评论
  if (!isPostApproved.value) {
    ElMessage.warning('帖子未通过审核，无法评论')
    return
  }
  if (!commentContent.value.trim()) {
    ElMessage.warning('请输入评论内容')
    return
  }
  try {
    await commentApi.add({
      postId: route.params.id,
      content: commentContent.value,
      isAnonymous: commentIsAnonymous.value
    })
    ElMessage.success('评论成功')
    commentContent.value = ''
    commentIsAnonymous.value = 0 // 重置为默认值
    loadComments()
    loadPost()
  } catch (error) {
    ElMessage.error('评论失败')
  }
}

const handleEdit = () => {
  router.push({ path: '/publish', query: { postId: post.value.id } })
}

const handleDelete = async () => {
  try {
    await ElMessageBox.confirm('确定要删除这篇帖子吗？删除后无法恢复。', '确认删除', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    })
    await postApi.delete(post.value.id)
    ElMessage.success('删除成功')
    router.push('/home')
  } catch (error) {
    if (error !== 'cancel') {
      ElMessage.error('删除失败')
    }
  }
}

const handleHide = async () => {
  try {
    await postApi.hide(post.value.id)
    ElMessage.success('已隐藏')
    loadPost()
  } catch (error) {
    ElMessage.error('操作失败')
  }
}

const handleShow = async () => {
  try {
    await postApi.show(post.value.id)
    ElMessage.success('已展示')
    loadPost()
  } catch (error) {
    ElMessage.error('操作失败')
  }
}

// 判断是否是我的评论（匿名评论也记录userId，所以可以判断）
const isMyComment = (comment) => {
  if (!userStore.isLogin || !userStore.userInfo) return false
  return comment.userId === userStore.userInfo.id
}

// 与帖子发布人私聊
const handleChatWithPostUser = async () => {
  if (!userStore.isLogin) {
    ElMessage.warning('请先登录')
    return
  }
  if (!post.value || !post.value.userId) {
    ElMessage.warning('无法获取用户信息')
    return
  }
  try {
    const res = await chatApi.getOrCreateSession({ otherUserId: post.value.userId })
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
    loadPost()
  } catch (error) {
    if (error !== 'cancel') {
      ElMessage.error('删除失败')
    }
  }
}

// 点击回复按钮
const handleReplyClick = (parentComment, childComment = null) => {
  if (!userStore.isLogin) {
    ElMessage.warning('请先登录')
    return
  }
  // 未审核通过的帖子不能回复
  if (!isPostApproved.value) {
    ElMessage.warning('帖子未通过审核，无法回复')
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
    // 确定parentId：如果回复的是子评论，parentId应该是子评论的ID；如果回复的是顶级评论，parentId就是顶级评论的ID
    // 这样后端可以正确识别被回复的评论，并给对应的作者发送@提醒消息
    const parentId = childComment ? childComment.id : replyingTo.value
    
    await commentApi.add({
      postId: route.params.id,
      parentId: parentId,
      content: replyContent.value,
      isAnonymous: replyIsAnonymous.value
    })
    ElMessage.success('回复成功')
    handleCancelReply()
    loadComments()
    loadPost()
  } catch (error) {
    ElMessage.error('回复失败')
  }
}

onMounted(async () => {
  await loadSections()
  await loadPost()
  // 只有审核通过的帖子才加载评论
  if (isPostApproved.value) {
    await loadComments()
  }
  // 检查是否已关注
  if (userStore.isLogin && post.value && post.value.userId && !post.value.isAnonymous && !isMyPost.value) {
    try {
      const res = await userFollowApi.isFollowing(post.value.userId)
      isFollowing.value = res.data
    } catch (error) {
      console.error('检查关注状态失败', error)
    }
  }
  
  // 如果URL中有focus=comment参数，滚动到评论区域
  if (route.query.focus === 'comment') {
    await nextTick()
    setTimeout(() => {
      const commentCard = document.querySelector('.comment-card')
      if (commentCard) {
        commentCard.scrollIntoView({ behavior: 'smooth', block: 'start' })
        // 聚焦到评论输入框
        const textarea = commentCard.querySelector('textarea')
        if (textarea) {
          textarea.focus()
        }
      }
    }, 300) // 延迟一下确保DOM完全渲染
  }
})
</script>

<style scoped>
.post-detail-page {
  padding: 20px 0;
  width: 100%;
  box-sizing: border-box;
}

.post-card {
  margin-bottom: 20px;
}

.post-header {
  margin-bottom: 20px;
}

.post-header h1 {
  margin: 0 0 10px 0;
  font-size: 24px;
}

.post-meta {
  display: flex;
  gap: 15px;
  font-size: 14px;
  color: #909399;
}

.post-content {
  margin: 20px 0;
  line-height: 1.8;
}

.post-images {
  margin: 20px 0;
  display: flex;
  flex-wrap: wrap;
  gap: 10px;
}

.post-actions {
  margin-top: 20px;
  padding-top: 20px;
  border-top: 1px solid #e4e7ed;
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.my-post-actions {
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
