<template>
  <div class="chat-page">
    <el-row :gutter="20" style="height: calc(100vh - 120px)">
      <!-- 会话列表 -->
      <el-col :span="6">
        <el-card style="height: 100%">
          <template #header>
            <div class="chat-header">
              <div class="chat-header-left">
                <span>私聊</span>
                <el-badge :value="chatUnreadCount" :hidden="chatUnreadCount === 0">
                  <el-icon><ChatLineRound /></el-icon>
                </el-badge>
              </div>
              <el-button
                type="primary"
                size="small"
                :disabled="chatUnreadCount === 0"
                @click="handleMarkAllAsRead"
                :loading="markingAllAsRead"
              >
                全部已读
              </el-button>
            </div>
          </template>
          <div class="session-list">
            <div
              v-for="session in sessions"
              :key="session.id"
              class="session-item"
              :class="{ active: currentSession?.id === session.id }"
              @click="selectSession(session)"
            >
              <el-avatar :src="session.otherUser?.avatar" :size="40">
                {{ session.otherUser?.nickname?.charAt(0) || 'U' }}
              </el-avatar>
              <div class="session-info">
                <div class="session-name">{{ session.otherUser?.nickname || '用户' }}</div>
                <div class="session-preview">
                  <span v-if="session.lastMessage">
                    <span v-if="session.lastMessage.messageType === 2">[图片]</span>
                    <span v-else>{{ session.lastMessage.content }}</span>
                  </span>
                  <span v-else>暂无消息</span>
                </div>
              </div>
              <div class="session-meta">
                <el-badge v-if="session.unreadCount > 0" :value="session.unreadCount" class="unread-badge" />
                <span v-if="session.lastMessageTime" class="session-time">
                  {{ formatDateTime(session.lastMessageTime) }}
                </span>
              </div>
            </div>
            <el-empty v-if="sessions.length === 0" description="暂无会话" />
          </div>
        </el-card>
      </el-col>

      <!-- 聊天窗口 -->
      <el-col :span="18">
        <el-card v-if="currentSession" style="height: 100%; display: flex; flex-direction: column">
          <template #header>
            <div class="chat-window-header">
              <el-avatar :src="currentSession.otherUser?.avatar" :size="32">
                {{ currentSession.otherUser?.nickname?.charAt(0) || 'U' }}
              </el-avatar>
              <span style="margin-left: 10px">{{ currentSession.otherUser?.nickname || '用户' }}</span>
              <el-tag v-if="isFollowingOtherUser" type="success" size="small" style="margin-left: 10px">已关注</el-tag>
            </div>
          </template>
          
          <!-- 消息列表 -->
          <div class="message-list" ref="messageListRef">
            <div
              v-for="message in messages"
              :key="message.id"
              class="message-item"
              :class="{ 'message-right': message.fromUserId === userStore.userInfo?.id }"
            >
              <el-avatar :src="message.fromUser?.avatar" :size="32">
                {{ message.fromUser?.nickname?.charAt(0) || 'U' }}
              </el-avatar>
              <div class="message-content-wrapper">
                <div class="message-content">
                  <div v-if="message.messageType === 2" class="message-image">
                    <el-image
                      :src="message.imageUrl"
                      fit="cover"
                      :preview-src-list="[message.imageUrl]"
                      style="max-width: 300px; max-height: 300px; border-radius: 4px"
                    />
                  </div>
                  <div v-else class="message-text">{{ message.content }}</div>
                </div>
                <div class="message-meta">
                  <span class="message-time">{{ formatDateTime(message.createTime) }}</span>
                  <el-icon v-if="message.fromUserId === userStore.userInfo?.id" class="read-icon">
                    <Check v-if="message.isRead === 1" />
                    <Clock v-else />
                  </el-icon>
                </div>
              </div>
            </div>
            <el-empty v-if="messages.length === 0" description="暂无消息，开始聊天吧" />
          </div>

          <!-- 输入区域 -->
          <div class="input-area">
            <div class="input-toolbar">
              <el-upload
                :action="uploadAction"
                :headers="uploadHeaders"
                :show-file-list="false"
                :on-success="handleImageUpload"
                :before-upload="beforeImageUpload"
              >
                <el-button :icon="Picture" circle />
              </el-upload>
            </div>
            <el-input
              v-model="inputContent"
              type="textarea"
              :rows="3"
              placeholder="输入消息..."
              @keydown.enter.exact.prevent="handleSend"
              @keydown.enter.shift.exact="handleSend"
            />
            <el-button type="primary" @click="handleSend" :loading="sending">发送</el-button>
          </div>
        </el-card>
        <el-card v-else style="height: 100%; display: flex; align-items: center; justify-content: center">
          <el-empty description="请选择一个会话开始聊天" />
        </el-card>
      </el-col>
    </el-row>
  </div>
</template>

<script setup>
import { ref, onMounted, onUnmounted, nextTick, watch } from 'vue'
import { useRoute } from 'vue-router'
import { useUserStore } from '@/store/user'
import { chatApi, fileApi, userFollowApi } from '@/api'
import { ElMessage } from 'element-plus'
import { ChatLineRound, Picture, Check, Clock } from '@element-plus/icons-vue'
import { formatDateTime } from '@/utils/formatTime'

const route = useRoute()
const userStore = useUserStore()
const sessions = ref([])
const currentSession = ref(null)
const messages = ref([])
const inputContent = ref('')
const sending = ref(false)
const chatUnreadCount = ref(0)
const messageListRef = ref(null)
const markingAllAsRead = ref(false)
const isFollowingOtherUser = ref(false)
let refreshTimer = null

const uploadAction = '/api/file/upload/image'
const uploadHeaders = {
  Authorization: `Bearer ${userStore.token}`
}

// 加载会话列表
const loadSessions = async () => {
  // 如果用户未登录，直接返回，不显示错误
  if (!userStore.isLogin) {
    return
  }
  
  try {
    const res = await chatApi.getSessions()
    sessions.value = res.data
    // 计算总未读数
    chatUnreadCount.value = sessions.value.reduce((sum, s) => sum + (s.unreadCount || 0), 0)
  } catch (error) {
    // 如果是401错误（未登录），静默处理，不显示错误提示
    if (error.response && error.response.status === 401) {
      return
    }
    // 其他错误才显示提示
    ElMessage.error('加载会话列表失败')
  }
}

// 选择会话
const selectSession = async (session) => {
  currentSession.value = session
  messages.value = []
  inputContent.value = ''
  
  // 加载消息
  await loadMessages()
  
  // 检查是否已关注对方
  if (session.otherUser?.id && userStore.isLogin) {
    try {
      const res = await userFollowApi.isFollowing(session.otherUser.id)
      isFollowingOtherUser.value = res.data
    } catch (error) {
      console.error('检查关注状态失败', error)
    }
  }
  
  // 标记为已读
  if (session.unreadCount > 0) {
    try {
      await chatApi.markAsRead(session.id)
      session.unreadCount = 0
      await loadSessions()
    } catch (error) {
      console.error('标记已读失败', error)
    }
  }
}

// 加载消息
const loadMessages = async () => {
  if (!currentSession.value) return
  try {
    const res = await chatApi.getMessages({
      sessionId: currentSession.value.id,
      current: 1,
      size: 50
    })
    messages.value = res.data.records.reverse() // 反转顺序，最新的在底部
    scrollToBottom()
  } catch (error) {
    ElMessage.error('加载消息失败')
  }
}

// 发送消息
const handleSend = async () => {
  if (!currentSession.value) {
    ElMessage.warning('请先选择会话')
    return
  }
  if (!inputContent.value.trim()) {
    return
  }
  
  sending.value = true
  try {
    await chatApi.sendMessage({
      sessionId: currentSession.value.id,
      toUserId: currentSession.value.otherUser.id,
      content: inputContent.value.trim(),
      messageType: 1
    })
    inputContent.value = ''
    await loadMessages()
    await loadSessions()
  } catch (error) {
    ElMessage.error('发送失败')
  } finally {
    sending.value = false
  }
}

// 图片上传前验证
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

// 图片上传成功
const handleImageUpload = async (response) => {
  if (!currentSession.value) {
    ElMessage.warning('请先选择会话')
    return
  }
  
  if (response.code === 200 && response.data) {
    try {
      await chatApi.sendMessage({
        sessionId: currentSession.value.id,
        toUserId: currentSession.value.otherUser.id,
        imageUrl: response.data,
        messageType: 2
      })
      await loadMessages()
      await loadSessions()
    } catch (error) {
      ElMessage.error('发送图片失败')
    }
  } else {
    ElMessage.error('图片上传失败')
  }
}

// 滚动到底部
const scrollToBottom = () => {
  nextTick(() => {
    if (messageListRef.value) {
      messageListRef.value.scrollTop = messageListRef.value.scrollHeight
    }
  })
}

// 监听消息变化，自动滚动
watch(messages, () => {
  scrollToBottom()
}, { deep: true })

// 从路由参数中打开指定会话
const openSessionById = async (sessionId) => {
  try {
    await loadSessions()
    const session = sessions.value.find(s => s.id === sessionId)
    if (session) {
      await selectSession(session)
    }
  } catch (error) {
    console.error('打开会话失败', error)
  }
}

// 全部已读
const handleMarkAllAsRead = async () => {
  if (chatUnreadCount.value === 0) {
    return
  }
  
  markingAllAsRead.value = true
  try {
    await chatApi.markAllAsRead()
    ElMessage.success('已全部标记为已读')
    // 刷新会话列表
    await loadSessions()
    // 如果当前有选中的会话，也更新其未读数
    if (currentSession.value) {
      currentSession.value.unreadCount = 0
    }
  } catch (error) {
    ElMessage.error('标记失败')
  } finally {
    markingAllAsRead.value = false
  }
}

onMounted(async () => {
  if (!userStore.isLogin) {
    ElMessage.warning('请先登录')
    return
  }
  await loadSessions()
  
  // 如果路由中有sessionId参数，打开指定会话
  if (route.query.sessionId) {
    await openSessionById(Number(route.query.sessionId))
  }
  
  // 定时刷新会话列表
  refreshTimer = setInterval(loadSessions, 10000) // 10秒刷新一次
})

onUnmounted(() => {
  // 清理定时器
  if (refreshTimer) {
    clearInterval(refreshTimer)
    refreshTimer = null
  }
})
</script>

<style scoped>
.chat-page {
  padding: 20px 0;
  width: 100%;
  box-sizing: border-box;
}

.chat-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.chat-header-left {
  display: flex;
  align-items: center;
  gap: 8px;
}

.session-list {
  display: flex;
  flex-direction: column;
  gap: 10px;
  max-height: calc(100vh - 200px);
  overflow-y: auto;
}

.session-item {
  display: flex;
  align-items: center;
  padding: 12px;
  border: 1px solid #e4e7ed;
  border-radius: 4px;
  cursor: pointer;
  transition: all 0.3s;
  gap: 10px;
}

.session-item:hover {
  background: #f5f7fa;
}

.session-item.active {
  background: #ecf5ff;
  border-color: #409eff;
}

.session-info {
  flex: 1;
  min-width: 0;
}

.session-name {
  font-weight: bold;
  margin-bottom: 4px;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.session-preview {
  font-size: 12px;
  color: #909399;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.session-meta {
  display: flex;
  flex-direction: column;
  align-items: flex-end;
  gap: 4px;
}

.session-time {
  font-size: 12px;
  color: #909399;
}

.unread-badge {
  margin-top: 4px;
}

.chat-window-header {
  display: flex;
  align-items: center;
}

.message-list {
  flex: 1;
  overflow-y: auto;
  padding: 20px;
  display: flex;
  flex-direction: column;
  gap: 15px;
}

.message-item {
  display: flex;
  gap: 10px;
  align-items: flex-start;
}

.message-item.message-right {
  flex-direction: row-reverse;
}

.message-content-wrapper {
  max-width: 60%;
  display: flex;
  flex-direction: column;
  gap: 4px;
}

.message-item.message-right .message-content-wrapper {
  align-items: flex-end;
}

.message-content {
  padding: 10px 15px;
  background: #f0f2f5;
  border-radius: 8px;
  word-wrap: break-word;
}

.message-item.message-right .message-content {
  background: #409eff;
  color: white;
}

.message-text {
  margin: 0;
}

.message-image {
  margin: 0;
}

.message-meta {
  display: flex;
  align-items: center;
  gap: 5px;
  font-size: 12px;
  color: #909399;
}

.message-item.message-right .message-meta {
  flex-direction: row-reverse;
}

.message-time {
  margin: 0;
}

.read-icon {
  font-size: 14px;
}

.input-area {
  border-top: 1px solid #e4e7ed;
  padding: 15px;
  display: flex;
  flex-direction: column;
  gap: 10px;
}

.input-toolbar {
  display: flex;
  gap: 10px;
}
</style>
