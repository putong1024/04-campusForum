<template>
  <div class="message-center-page">
      <el-row :gutter="20">
        <el-col :span="6">
          <el-card>
            <template #header>
              <div class="message-header">
                <span>消息中心</span>
                <el-badge :value="unreadCount" :hidden="unreadCount === 0">
                  <el-icon><Bell /></el-icon>
                </el-badge>
              </div>
            </template>
            <el-menu :default-active="activeType" @select="handleTypeChange">
              <el-menu-item index="">
                <el-icon><Message /></el-icon>
                <span>全部消息</span>
                <el-badge v-if="getUnreadCountByType('') > 0" :value="getUnreadCountByType('')" class="badge" />
              </el-menu-item>
              <el-menu-item :index="1" @click="goToChat">
                <el-icon><ChatLineRound /></el-icon>
                <span>私信</span>
                <el-badge v-if="chatUnreadCount > 0" :value="chatUnreadCount" class="badge" />
              </el-menu-item>
              <el-menu-item :index="2">
                <el-icon><Bell /></el-icon>
                <span>@提醒</span>
                <el-badge v-if="getUnreadCountByType(2) > 0" :value="getUnreadCountByType(2)" class="badge" />
              </el-menu-item>
              <el-menu-item :index="5">
                <el-icon><Bell /></el-icon>
                <span>系统通知</span>
                <el-badge v-if="getUnreadCountByType(5) > 0" :value="getUnreadCountByType(5)" class="badge" />
              </el-menu-item>
            </el-menu>
          </el-card>
        </el-col>
        <el-col :span="18">
          <el-card>
            <template #header>
              <span>消息列表</span>
            </template>
            <div class="message-list">
              <div
                v-for="message in messages"
                :key="message.id"
                class="message-item"
                :class="{ unread: message.isRead === 0 }"
                @click="handleRead(message)"
              >
                <div class="message-content">
                  <div class="message-title">
                    <span>{{ getMessageTypeName(message.type) }}</span>
                    <el-tag v-if="message.isRead === 0" type="danger" size="small">未读</el-tag>
                  </div>
                  <p class="message-text">{{ message.content }}</p>
                  <span class="message-time">{{ formatDateTime(message.createTime) }}</span>
                </div>
              </div>
              <el-empty v-if="messages.length === 0" description="暂无消息" />
            </div>
            <el-pagination
              v-model:current-page="current"
              v-model:page-size="size"
              :total="total"
              @current-change="loadMessages"
              style="margin-top: 20px; justify-content: center"
            />
          </el-card>
        </el-col>
      </el-row>
    </div>
</template>

<script setup>
import { ref, onMounted, computed } from 'vue'
import { useRouter } from 'vue-router'
import { useUserStore } from '@/store/user'
import { messageApi, chatApi } from '@/api'
import { ElMessage } from 'element-plus'
import { Bell, Message, ChatLineRound } from '@element-plus/icons-vue'

const router = useRouter()
const userStore = useUserStore()
const activeType = ref('')
const messages = ref([])
const current = ref(1)
const size = ref(10)
const total = ref(0)
const unreadCount = ref(0)
const chatUnreadCount = ref(0)

const getMessageTypeName = (type) => {
  const map = { 1: '私信', 2: '@提醒', 3: '点赞', 4: '评论', 5: '系统通知' }
  return map[type] || '未知'
}

import { formatDateTime } from '@/utils/formatTime'

const loadMessages = async () => {
  try {
    const res = await messageApi.getMyMessages({
      current: current.value,
      size: size.value,
      type: activeType.value || null
    })
    messages.value = res.data.records
    total.value = res.data.total
  } catch (error) {
    ElMessage.error('加载消息失败')
  }
}

const loadUnreadCount = async () => {
  try {
    const res = await messageApi.getUnreadCount()
    unreadCount.value = res.data
    
    // 加载私聊未读数
    try {
      const chatRes = await chatApi.getUnreadCount()
      chatUnreadCount.value = chatRes.data
    } catch (error) {
      console.error('加载私聊未读数失败', error)
    }
  } catch (error) {
    console.error('加载未读消息数失败', error)
  }
}

const handleTypeChange = (type) => {
  activeType.value = type
  current.value = 1
  loadMessages()
}

const handleRead = async (message) => {
  if (message.isRead === 0) {
    try {
      await messageApi.markAsRead(message.id)
      message.isRead = 1
      unreadCount.value = Math.max(0, unreadCount.value - 1)
    } catch (error) {
      console.error('标记已读失败', error)
    }
  }
  
  // 如果是私信消息，跳转到私聊页面
  if (message.type === 1 && message.fromUserId) {
    try {
      const res = await chatApi.getOrCreateSession({ otherUserId: message.fromUserId })
      router.push({ path: '/chat', query: { sessionId: res.data.id } })
    } catch (error) {
      console.error('打开私聊失败', error)
    }
  }
  
  // 如果是@提醒消息，跳转到帖子详情页并定位到评论区域
  if (message.type === 2 && message.relatedId) {
    router.push({ 
      path: `/post/${message.relatedId}`, 
      query: { focus: 'comment' } 
    })
  }
}

const getUnreadCountByType = (type) => {
  if (!type) return unreadCount.value + chatUnreadCount.value
  if (type === 1) return chatUnreadCount.value
  return messages.value.filter(m => m.type === type && m.isRead === 0).length
}

const goToChat = () => {
  router.push('/chat')
}

onMounted(() => {
  if (!userStore.isLogin) {
    ElMessage.warning('请先登录')
    return
  }
  loadMessages()
  loadUnreadCount()
  // 定时刷新未读消息数
  setInterval(loadUnreadCount, 30000) // 30秒刷新一次
})
</script>

<style scoped>
.message-center-page {
  padding: 20px 0;
  width: 100%;
  box-sizing: border-box;
}

.message-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.badge {
  margin-left: auto;
  display: flex;
  align-items: center;
}

:deep(.el-menu-item) {
  display: flex;
  align-items: center;
}

:deep(.el-badge) {
  display: flex;
  align-items: center;
}

.message-list {
  display: flex;
  flex-direction: column;
  gap: 10px;
}

.message-item {
  padding: 15px;
  border: 1px solid #e4e7ed;
  border-radius: 4px;
  cursor: pointer;
  transition: all 0.3s;
}

.message-item:hover {
  background: #f5f7fa;
}

.message-item.unread {
  background: #ecf5ff;
  border-color: #b3d8ff;
}

.message-content {
  display: flex;
  flex-direction: column;
  gap: 8px;
}

.message-title {
  display: flex;
  justify-content: space-between;
  align-items: center;
  font-weight: bold;
}

.message-text {
  color: #606266;
  margin: 0;
}

.message-time {
  font-size: 12px;
  color: #909399;
}
</style>
