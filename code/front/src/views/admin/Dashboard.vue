<template>
  <div class="dashboard">
    <!-- 统计卡片 -->
    <el-row :gutter="20" class="stats-row">
      <el-col :span="6">
        <el-card class="stat-card stat-card-user" shadow="hover">
          <div class="stat-item">
            <div class="stat-icon user-icon">
              <el-icon><User /></el-icon>
            </div>
            <div class="stat-content">
              <div class="stat-value">{{ stats.userCount || 0 }}</div>
              <div class="stat-label">用户总数</div>
              <div class="stat-today">今日新增: {{ stats.todayUserCount || 0 }}</div>
            </div>
          </div>
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card class="stat-card stat-card-post" shadow="hover">
          <div class="stat-item">
            <div class="stat-icon post-icon">
              <el-icon><Document /></el-icon>
            </div>
            <div class="stat-content">
              <div class="stat-value">{{ stats.postCount || 0 }}</div>
              <div class="stat-label">帖子总数</div>
              <div class="stat-today">今日新增: {{ stats.todayPostCount || 0 }}</div>
            </div>
          </div>
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card class="stat-card stat-card-comment" shadow="hover">
          <div class="stat-item">
            <div class="stat-icon comment-icon">
              <el-icon><ChatLineRound /></el-icon>
            </div>
            <div class="stat-content">
              <div class="stat-value">{{ stats.commentCount || 0 }}</div>
              <div class="stat-label">评论总数</div>
              <div class="stat-today">今日新增: {{ stats.todayCommentCount || 0 }}</div>
            </div>
          </div>
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card class="stat-card stat-card-section" shadow="hover">
          <div class="stat-item">
            <div class="stat-icon section-icon">
              <el-icon><FolderOpened /></el-icon>
            </div>
            <div class="stat-content">
              <div class="stat-value">{{ stats.sectionCount || 0 }}</div>
              <div class="stat-label">板块总数</div>
              <div class="stat-today">待审核: {{ stats.pendingPostCount || 0 }}</div>
            </div>
          </div>
        </el-card>
      </el-col>
    </el-row>

    <!-- 图表和待审核列表 -->
    <el-row :gutter="20" class="content-row">
      <!-- 趋势图表 -->
      <el-col :span="16">
        <el-card shadow="hover">
          <template #header>
            <div class="card-header">
              <span>最近7天帖子发布趋势</span>
              <el-button text @click="loadStatistics">
                <el-icon><Refresh /></el-icon>
                刷新
              </el-button>
            </div>
          </template>
          <div class="chart-container" v-loading="loading">
            <div class="trend-chart">
              <div class="chart-bars">
                <div
                  v-for="(value, date) in trendData"
                  :key="date"
                  class="chart-bar-item"
                >
                  <div class="bar-wrapper">
                    <div
                      class="bar"
                      :style="{ height: getBarHeight(value) + '%' }"
                    ></div>
                  </div>
                  <div class="bar-label">{{ formatDate(date) }}</div>
                  <div class="bar-value">{{ value }}</div>
                </div>
              </div>
            </div>
          </div>
        </el-card>
      </el-col>

      <!-- 待审核帖子 -->
      <el-col :span="8">
        <el-card shadow="hover">
          <template #header>
            <div class="card-header">
              <span>待审核帖子</span>
              <el-badge :value="stats.pendingPostCount || 0" :max="99">
                <el-button text @click="goToPosts">
                  查看全部
                  <el-icon><ArrowRight /></el-icon>
                </el-button>
              </el-badge>
            </div>
          </template>
          <div class="pending-list" v-loading="loading">
            <div v-if="pendingPosts.length === 0" class="empty-state">
              <el-empty description="暂无待审核帖子" :image-size="80" />
            </div>
            <div
              v-for="post in pendingPosts"
              :key="post.id"
              class="pending-item"
              @click="handleAuditPost(post)"
            >
              <div class="pending-title">{{ post.title }}</div>
              <div class="pending-meta">
                <span class="pending-time">{{ formatDateTime(post.createTime) }}</span>
                <el-tag size="small" type="info">待审核</el-tag>
              </div>
            </div>
          </div>
        </el-card>
      </el-col>
    </el-row>

    <!-- 快捷操作 -->
    <el-row :gutter="20" class="action-row">
      <el-col :span="24">
        <el-card shadow="hover">
          <template #header>
            <span>快捷操作</span>
          </template>
          <div class="quick-actions">
            <el-button type="primary" @click="goToPosts">
              <el-icon><Document /></el-icon>
              帖子管理
            </el-button>
            <el-button type="success" @click="goToUsers">
              <el-icon><User /></el-icon>
              用户管理
            </el-button>
            <el-button type="warning" @click="goToSections">
              <el-icon><FolderOpened /></el-icon>
              板块管理
            </el-button>
            <el-button type="info" @click="goToComments">
              <el-icon><ChatLineRound /></el-icon>
              评论管理
            </el-button>
          </div>
        </el-card>
      </el-col>
    </el-row>
  </div>
</template>

<script setup>
import { ref, onMounted, computed } from 'vue'
import { useRouter } from 'vue-router'
import { adminApi, postApi } from '@/api'
import { ElMessage } from 'element-plus'
import { User, Document, ChatLineRound, FolderOpened, Refresh, ArrowRight } from '@element-plus/icons-vue'

const router = useRouter()

const stats = ref({
  userCount: 0,
  postCount: 0,
  commentCount: 0,
  sectionCount: 0,
  pendingPostCount: 0,
  todayUserCount: 0,
  todayPostCount: 0,
  todayCommentCount: 0
})

const pendingPosts = ref([])
const trendData = ref({})
const loading = ref(false)

const loadStatistics = async () => {
  loading.value = true
  try {
    const res = await adminApi.getStatistics()
    if (res.code === 200) {
      const data = res.data
      stats.value = {
        userCount: data.userCount || 0,
        postCount: data.postCount || 0,
        commentCount: data.commentCount || 0,
        sectionCount: data.sectionCount || 0,
        pendingPostCount: data.pendingPostCount || 0,
        todayUserCount: data.todayUserCount || 0,
        todayPostCount: data.todayPostCount || 0,
        todayCommentCount: data.todayCommentCount || 0
      }
      pendingPosts.value = data.pendingPosts || []
      trendData.value = data.trendData || {}
    }
  } catch (error) {
    ElMessage.error('加载统计数据失败')
    console.error(error)
  } finally {
    loading.value = false
  }
}

const getBarHeight = (value) => {
  const maxValue = Math.max(...Object.values(trendData.value), 1)
  if (maxValue === 0) return 0
  return (value / maxValue) * 100
}

const formatDate = (dateStr) => {
  const date = new Date(dateStr)
  const month = date.getMonth() + 1
  const day = date.getDate()
  return `${month}/${day}`
}

import { formatDateTime } from '@/utils/formatTime'

const handleAuditPost = (post) => {
  router.push(`/admin/posts`)
}

const goToPosts = () => {
  router.push('/admin/posts')
}

const goToUsers = () => {
  router.push('/admin/users')
}

const goToSections = () => {
  router.push('/admin/sections')
}

const goToComments = () => {
  router.push('/admin/comments')
}

onMounted(() => {
  loadStatistics()
})
</script>

<style scoped>
.dashboard {
  min-height: calc(100vh - 100px);
}

.stats-row {
  margin-bottom: 20px;
}

.stat-card {
  border-radius: 8px;
  transition: all 0.3s;
  border: none;
}

.stat-card:hover {
  transform: translateY(-5px);
}

.stat-card-user {
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
}

.stat-card-post {
  background: linear-gradient(135deg, #f093fb 0%, #f5576c 100%);
}

.stat-card-comment {
  background: linear-gradient(135deg, #4facfe 0%, #00f2fe 100%);
}

.stat-card-section {
  background: linear-gradient(135deg, #43e97b 0%, #38f9d7 100%);
}

.stat-item {
  display: flex;
  align-items: center;
  padding: 10px 0;
}

.stat-icon {
  width: 60px;
  height: 60px;
  border-radius: 12px;
  display: flex;
  align-items: center;
  justify-content: center;
  margin-right: 15px;
  font-size: 28px;
  color: #fff;
  background: rgba(255, 255, 255, 0.2);
  backdrop-filter: blur(10px);
}

.stat-content {
  flex: 1;
}

.stat-value {
  font-size: 36px;
  font-weight: bold;
  color: #fff;
  margin-bottom: 5px;
  line-height: 1;
}

.stat-label {
  font-size: 14px;
  color: rgba(255, 255, 255, 0.9);
  margin-bottom: 5px;
}

.stat-today {
  font-size: 12px;
  color: rgba(255, 255, 255, 0.7);
}

.content-row {
  margin-bottom: 20px;
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  font-weight: 500;
}

.chart-container {
  height: 300px;
  padding: 20px 0;
}

.trend-chart {
  height: 100%;
  display: flex;
  align-items: flex-end;
}

.chart-bars {
  display: flex;
  justify-content: space-around;
  align-items: flex-end;
  width: 100%;
  height: 100%;
  padding: 0 20px;
}

.chart-bar-item {
  flex: 1;
  display: flex;
  flex-direction: column;
  align-items: center;
  margin: 0 5px;
}

.bar-wrapper {
  width: 100%;
  height: 200px;
  display: flex;
  align-items: flex-end;
  justify-content: center;
  margin-bottom: 10px;
}

.bar {
  width: 80%;
  background: linear-gradient(180deg, #409eff 0%, #66b1ff 100%);
  border-radius: 4px 4px 0 0;
  min-height: 4px;
  transition: all 0.3s;
  cursor: pointer;
}

.bar:hover {
  opacity: 0.8;
  transform: scaleY(1.05);
}

.bar-label {
  font-size: 12px;
  color: #909399;
  margin-bottom: 5px;
}

.bar-value {
  font-size: 14px;
  font-weight: 500;
  color: #303133;
}

.pending-list {
  max-height: 400px;
  overflow-y: auto;
}

.empty-state {
  padding: 40px 0;
}

.pending-item {
  padding: 15px;
  border-bottom: 1px solid #f0f0f0;
  cursor: pointer;
  transition: all 0.3s;
  border-radius: 4px;
  margin-bottom: 8px;
}

.pending-item:hover {
  background: #f5f7fa;
  transform: translateX(5px);
}

.pending-item:last-child {
  border-bottom: none;
  margin-bottom: 0;
}

.pending-title {
  font-size: 14px;
  color: #303133;
  margin-bottom: 8px;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
  font-weight: 500;
}

.pending-meta {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.pending-time {
  font-size: 12px;
  color: #909399;
}

.action-row {
  margin-bottom: 20px;
}

.quick-actions {
  display: flex;
  gap: 15px;
  flex-wrap: wrap;
}

.quick-actions .el-button {
  flex: 1;
  min-width: 150px;
}
</style>
