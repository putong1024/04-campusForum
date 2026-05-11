<template>
  <div class="study-service-detail" v-loading="loading">
    <el-card v-if="item">
      <template #header>
        <div class="header-content">
          <h2>{{ item.title }}</h2>
          <div>
            <el-tag :type="getTypeTagType(item.type)">{{ getTypeName(item.type) }}</el-tag>
          </div>
        </div>
      </template>
      <div class="detail-content">
        <p v-if="item.category" class="category">分类：{{ item.category }}</p>
        <div class="content-text">{{ item.content }}</div>
        
        <!-- 图片/视频展示 -->
        <div v-if="getImageList(item.images).length > 0" class="images-section">
          <h3>图片/视频</h3>
          <div class="images-list">
            <el-image
              v-for="(img, index) in getImageList(item.images)"
              :key="index"
              :src="img"
              fit="cover"
              :preview-src-list="getImageList(item.images)"
              :initial-index="index"
              class="detail-image"
            />
            <video
              v-for="(video, index) in getVideoList(item.images)"
              :key="'video-' + index"
              :src="video"
              controls
              class="detail-video"
            />
          </div>
        </div>
        
        <!-- 文件列表 -->
        <div v-if="getFileList(item.files).length > 0" class="files-section">
          <h3>文件下载</h3>
          <div class="files-list">
            <div v-for="(file, index) in getFileList(item.files)" :key="index" class="file-item">
              <el-icon><Document /></el-icon>
              <span class="file-name">{{ getFileName(file) }}</span>
              <el-button size="small" type="primary" @click="downloadFile(file)">下载</el-button>
            </div>
          </div>
        </div>
        
        <div class="meta-info">
          <span>浏览 {{ item.viewCount }}</span>
          <span>点赞 {{ item.likeCount }}</span>
          <span v-if="item.type === 1">下载 {{ item.downloadCount }}</span>
          <span>发布时间：{{ formatDateTime(item.createTime) }}</span>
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
    
    <!-- 评论区域 -->
    <el-card style="margin-top: 20px">
      <template #header>
        <h3>评论 ({{ comments.length }})</h3>
      </template>
      <div class="comment-form">
        <MentionTextarea
          v-model="commentText"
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
        <el-button type="primary" style="margin-top: 10px" @click="handleAddComment">发表评论</el-button>
      </div>
      <div class="comments-list">
        <div v-for="comment in comments" :key="comment.id" class="comment-item">
          <div class="comment-header">
            <span class="comment-author">
              {{ comment.isAnonymous === 1 ? '匿名用户' : (comment.user?.nickname || '未知用户') }}
            </span>
            <div style="display: flex; align-items: center; gap: 10px;">
              <span class="comment-time">{{ formatDateTime(comment.createTime) }}</span>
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
          <div class="comment-content">{{ comment.content }}</div>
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
import { studyServiceApi, commentApi, chatApi } from '@/api'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Document, ChatLineRound } from '@element-plus/icons-vue'
import MentionTextarea from '@/components/MentionTextarea.vue'

const route = useRoute()
const router = useRouter()
const userStore = useUserStore()

const loading = ref(false)
const item = ref(null)
const comments = ref([])
const commentText = ref('')
const commentIsAnonymous = ref(0) // 0-实名，1-匿名

const isMyItem = computed(() => {
  return userStore.isLogin && item.value && item.value.userId === userStore.userInfo?.id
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

const getImageList = (images) => {
  if (!images) return []
  try {
    const imgList = typeof images === 'string' ? JSON.parse(images) : images
    return Array.isArray(imgList) ? imgList.filter(url => {
      return !url.endsWith('.mp4') && !url.endsWith('.avi') && !url.endsWith('.mov') && !url.endsWith('.wmv') && !url.includes('video')
    }) : []
  } catch {
    return []
  }
}

const getVideoList = (images) => {
  if (!images) return []
  try {
    const imgList = typeof images === 'string' ? JSON.parse(images) : images
    return Array.isArray(imgList) ? imgList.filter(url => {
      return url.endsWith('.mp4') || url.endsWith('.avi') || url.endsWith('.mov') || url.endsWith('.wmv') || url.includes('video')
    }) : []
  } catch {
    return []
  }
}

const getFileList = (files) => {
  if (!files) return []
  try {
    const fileList = typeof files === 'string' ? JSON.parse(files) : files
    return Array.isArray(fileList) ? fileList : []
  } catch {
    return []
  }
}

const getFileName = (url) => {
  return url.split('/').pop()
}

const downloadFile = (url) => {
  window.open(url, '_blank')
  // 增加下载次数
  if (item.value && item.value.type === 1) {
    studyServiceApi.download(item.value.id).catch(() => {})
  }
}

const loadDetail = async () => {
  loading.value = true
  try {
    const res = await studyServiceApi.getById(route.params.id)
    item.value = res.data
    loadComments()
  } catch (error) {
    ElMessage.error('加载详情失败')
    router.back()
  } finally {
    loading.value = false
  }
}

const loadComments = async () => {
  try {
    const res = await commentApi.page({
      relatedId: route.params.id,
      relatedType: 'study_service',
      current: 1,
      size: 100
    })
    comments.value = res.data?.records || []
  } catch (error) {
    console.error('加载评论失败', error)
  }
}

const handleAddComment = async () => {
  if (!userStore.isLogin) {
    ElMessage.warning('请先登录')
    return
  }
  if (!commentText.value.trim()) {
    ElMessage.warning('请输入评论内容')
    return
  }
  try {
    await commentApi.add({
      relatedId: route.params.id,
      relatedType: 'study_service',
      content: commentText.value,
      isAnonymous: commentIsAnonymous.value
    })
    ElMessage.success('评论成功')
    commentText.value = ''
    commentIsAnonymous.value = 0 // 重置为默认值
    loadComments()
  } catch (error) {
    ElMessage.error('评论失败')
  }
}

// 判断是否是我的评论
const isMyComment = (comment) => {
  if (!userStore.isLogin || !userStore.userInfo) return false
  return comment.userId === userStore.userInfo.id
}

// 删除评论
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

const handleEdit = () => {
  router.push(`/study-service/edit/${item.value.id}`)
}

const handleDelete = async () => {
  try {
    await ElMessageBox.confirm('确定要删除吗？', '确认删除', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    })
    await studyServiceApi.delete(item.value.id)
    ElMessage.success('删除成功')
    router.push('/study-service')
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

onMounted(() => {
  loadDetail()
})
</script>

<style scoped>
.study-service-detail {
  padding: 20px 0;
  width: 100%;
  max-width: 1000px;
  margin: 0 auto;
  box-sizing: border-box;
}

.header-content {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.header-content h2 {
  margin: 0;
}

.detail-content {
  line-height: 1.8;
}

.category {
  color: #909399;
  font-size: 14px;
  margin-bottom: 15px;
}

.content-text {
  margin-bottom: 20px;
  white-space: pre-wrap;
  word-break: break-word;
}

.images-section,
.files-section {
  margin: 20px 0;
  padding: 15px;
  background: #f5f7fa;
  border-radius: 4px;
}

.images-section h3,
.files-section h3 {
  margin: 0 0 15px 0;
  font-size: 16px;
}

.images-list {
  display: flex;
  flex-wrap: wrap;
  gap: 10px;
}

.detail-image {
  width: 200px;
  height: 200px;
  border-radius: 4px;
  cursor: pointer;
}

.detail-video {
  width: 400px;
  max-height: 300px;
  border-radius: 4px;
}

.files-list {
  display: flex;
  flex-direction: column;
  gap: 10px;
}

.file-item {
  display: flex;
  align-items: center;
  gap: 10px;
  padding: 10px;
  background: #fff;
  border-radius: 4px;
}

.file-name {
  flex: 1;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.meta-info {
  margin-top: 20px;
  padding-top: 15px;
  border-top: 1px solid #e4e7ed;
  display: flex;
  gap: 20px;
  color: #909399;
  font-size: 14px;
}

.comment-form {
  margin-bottom: 20px;
}

.comments-list {
  display: flex;
  flex-direction: column;
  gap: 15px;
}

.comment-item {
  padding: 15px;
  background: #f5f7fa;
  border-radius: 4px;
}

.comment-header {
  display: flex;
  justify-content: space-between;
  margin-bottom: 10px;
}

.comment-author {
  font-weight: bold;
  color: #409eff;
}

.comment-time {
  color: #909399;
  font-size: 12px;
}

.comment-content {
  color: #606266;
  line-height: 1.6;
}
</style>
