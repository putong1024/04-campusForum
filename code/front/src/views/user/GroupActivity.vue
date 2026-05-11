<template>
  <div class="group-activity-page">
      <div class="action-bar">
        <el-button type="primary" @click="showPublishDialog = true">发布组局</el-button>
      </div>
      <el-tabs v-model="activeCategory" @tab-change="handleCategoryChange">
        <el-tab-pane label="全部" name="all"></el-tab-pane>
        <el-tab-pane label="拼车" name="1"></el-tab-pane>
        <el-tab-pane label="游戏组局" name="2"></el-tab-pane>
        <el-tab-pane label="外出组局" name="3"></el-tab-pane>
        <el-tab-pane label="其他" name="4"></el-tab-pane>
      </el-tabs>
      <div v-loading="loading">
        <el-row :gutter="20" v-if="items && items.length > 0">
          <el-col v-for="item in items" :key="item.id" :span="6">
            <el-card class="item-card" @click="viewDetail(item)">
              <div class="item-image" @click.stop="viewDetail(item)">
                <div class="no-image">暂无图片</div>
              </div>
              <div class="item-info">
                <div class="item-header" @click.stop>
                  <h4>{{ item.title }}</h4>
                  <div class="item-tags">
                    <el-tag :type="getCategoryTagType(item.category)" size="small">{{ getCategoryName(item.category) }}</el-tag>
                    <el-tag v-if="item.status === 4" type="info" size="small">已隐藏</el-tag>
                    <el-tag v-else-if="item.status === 2" type="warning" size="small">已满员</el-tag>
                  </div>
                </div>
                <p class="item-description">{{ item.description }}</p>
                <div class="item-meta">
                  <span v-if="item.location"><el-icon><Location /></el-icon> {{ item.location }}</span>
                  <span v-if="item.activityTime"><el-icon><Clock /></el-icon> {{ formatDateTime(item.activityTime) }}</span>
                  <span><el-icon><User /></el-icon> {{ item.currentParticipants }}/{{ item.maxParticipants }}</span>
                </div>
                <div class="item-footer" @click.stop>
                  <span class="item-time">{{ formatDateTime(item.createTime) }}</span>
                  <div class="item-actions">
                    <div v-if="userStore.isLogin && item.userId === userStore.userInfo?.id">
                      <el-button size="small" @click="handleEdit(item)">编辑</el-button>
                      <el-button v-if="item.status === 1" size="small" @click="handleHide(item)">隐藏</el-button>
                      <el-button v-else-if="item.status === 4" size="small" @click="handleShow(item)">展示</el-button>
                      <el-button size="small" type="danger" @click="handleDelete(item)">删除</el-button>
                    </div>
                    <div v-else-if="userStore.isLogin">
                      <el-button size="small" type="success" @click.stop="handleChat(item)">
                        <el-icon><ChatLineRound /></el-icon>
                        私聊
                      </el-button>
                      <el-button
                        size="small"
                        type="primary"
                        :disabled="item.status !== 1 || item.currentParticipants >= item.maxParticipants"
                        @click.stop="handleParticipate(item)"
                      >
                        {{ item.currentParticipants >= item.maxParticipants ? '已满员' : '参与' }}
                      </el-button>
                    </div>
                  </div>
                </div>
              </div>
            </el-card>
          </el-col>
        </el-row>
        <el-empty v-else-if="!loading" description="暂无组局信息" />
      </div>
      <el-pagination
        v-model:current-page="current"
        v-model:page-size="size"
        :total="total"
        @current-change="loadItems"
        style="margin-top: 20px; justify-content: center"
      />

      <!-- 发布/编辑对话框 -->
      <el-dialog v-model="showPublishDialog" :title="editingItem ? '编辑组局' : '发布组局'" width="600px">
        <el-form :model="form" label-width="100px">
          <el-form-item label="类别" required>
            <el-select v-model="form.category" placeholder="选择类别" style="width: 100%">
              <el-option label="拼车" :value="1" />
              <el-option label="游戏组局" :value="2" />
              <el-option label="外出组局" :value="3" />
              <el-option label="其他" :value="4" />
            </el-select>
          </el-form-item>
          <el-form-item label="标题" required>
            <el-input v-model="form.title" />
          </el-form-item>
          <el-form-item label="描述">
            <el-input v-model="form.description" type="textarea" :rows="4" />
          </el-form-item>
          <el-form-item label="地点">
            <el-input v-model="form.location" />
          </el-form-item>
          <el-form-item label="活动时间">
            <el-date-picker
              v-model="form.activityTime"
              type="datetime"
              placeholder="选择活动时间"
              style="width: 100%"
            />
          </el-form-item>
          <el-form-item label="最大人数" required>
            <el-input-number v-model="form.maxParticipants" :min="2" style="width: 100%" />
          </el-form-item>
          <el-form-item label="联系方式">
            <el-input v-model="form.contact" />
          </el-form-item>
        </el-form>
        <template #footer>
          <el-button @click="showPublishDialog = false">取消</el-button>
          <el-button type="primary" @click="editingItem ? handleUpdate() : handlePublish()">
            {{ editingItem ? '更新' : '发布' }}
          </el-button>
        </template>
      </el-dialog>
    </div>
</template>

<script setup>
import { ref, reactive, onMounted, watch } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { useUserStore } from '@/store/user'
import { groupActivityApi, chatApi } from '@/api'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Location, Clock, User, ChatLineRound } from '@element-plus/icons-vue'

const route = useRoute()
const router = useRouter()

const userStore = useUserStore()
const activeCategory = ref('all')
const items = ref([])
const current = ref(1)
const size = ref(10)
const total = ref(0)
const showPublishDialog = ref(false)
const loading = ref(false)
const editingItem = ref(null)

const form = reactive({
  category: 1,
  title: '',
  description: '',
  location: '',
  activityTime: null,
  maxParticipants: 2,
  contact: ''
})

const getCategoryName = (category) => {
  const map = { 1: '拼车', 2: '游戏组局', 3: '外出组局', 4: '其他' }
  return map[category] || '其他'
}

const getCategoryTagType = (category) => {
  const map = { 1: 'success', 2: 'warning', 3: 'info', 4: '' }
  return map[category] || ''
}

import { formatDateTime } from '@/utils/formatTime'

const loadItems = async () => {
  loading.value = true
  try {
    const res = await groupActivityApi.page({
      current: current.value,
      size: size.value,
      category: activeCategory.value === 'all' ? null : parseInt(activeCategory.value)
    })
    items.value = res.data?.records || []
    total.value = res.data?.total || 0
  } catch (error) {
    ElMessage.error('加载失败')
    items.value = []
    total.value = 0
  } finally {
    loading.value = false
  }
}

const handleCategoryChange = () => {
  current.value = 1
  loadItems()
}

const handlePublish = async () => {
  if (!form.title || !form.maxParticipants) {
    ElMessage.warning('请填写必填项')
    return
  }
  try {
    await groupActivityApi.publish(form)
    ElMessage.success('发布成功')
    showPublishDialog.value = false
    resetForm()
    loadItems()
  } catch (error) {
    ElMessage.error(error.message || '发布失败')
  }
}

const handleUpdate = async () => {
  if (!form.title || !form.maxParticipants) {
    ElMessage.warning('请填写必填项')
    return
  }
  try {
    await groupActivityApi.update({
      id: editingItem.value.id,
      ...form
    })
    ElMessage.success('更新成功')
    showPublishDialog.value = false
    editingItem.value = null
    resetForm()
    loadItems()
  } catch (error) {
    ElMessage.error(error.message || '更新失败')
  }
}

const resetForm = () => {
  Object.assign(form, {
    category: 1,
    title: '',
    description: '',
    location: '',
    activityTime: null,
    maxParticipants: 2,
    contact: ''
  })
}

const handleParticipate = async (item) => {
  if (!userStore.isLogin) {
    ElMessage.warning('请先登录')
    return
  }
  // 检查是否是发布者
  if (item.userId === userStore.userInfo?.id) {
    ElMessage.warning('不能参与自己发布的组局')
    return
  }
  try {
    await ElMessageBox.confirm('确定要参与该组局吗？', '提示', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'info'
    })
    await groupActivityApi.participate(item.id)
    ElMessage.success('参与成功')
    loadItems()
  } catch (error) {
    if (error !== 'cancel') {
      ElMessage.error(error.response?.data?.message || error.message || '参与失败')
    }
  }
}

const handleEdit = (item) => {
  editingItem.value = item
  Object.assign(form, {
    category: item.category,
    title: item.title,
    description: item.description || '',
    location: item.location || '',
    activityTime: item.activityTime ? new Date(item.activityTime) : null,
    maxParticipants: item.maxParticipants,
    contact: item.contact || ''
  })
  showPublishDialog.value = true
}

const handleHide = async (item) => {
  try {
    await ElMessageBox.confirm('确定要隐藏该组局吗？', '提示', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    })
    await groupActivityApi.hide(item.id)
    ElMessage.success('已隐藏')
    loadItems()
  } catch (error) {
    if (error !== 'cancel') {
      ElMessage.error(error.response?.data?.message || error.message || '操作失败')
    }
  }
}

const handleShow = async (item) => {
  try {
    await groupActivityApi.show(item.id)
    ElMessage.success('已展示')
    loadItems()
  } catch (error) {
    ElMessage.error(error.response?.data?.message || error.message || '操作失败')
  }
}

const handleDelete = async (item) => {
  try {
    await ElMessageBox.confirm('确定要删除吗？', '确认删除', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    })
    await groupActivityApi.delete(item.id)
    ElMessage.success('删除成功')
    loadItems()
  } catch (error) {
    if (error !== 'cancel') {
      ElMessage.error(error.response?.data?.message || error.message || '删除失败')
    }
  }
}

// 与发布者私聊
const handleChat = async (item) => {
  if (!userStore.isLogin) {
    ElMessage.warning('请先登录')
    return
  }
  if (!item || !item.userId) {
    ElMessage.warning('无法获取用户信息')
    return
  }
  try {
    const res = await chatApi.getOrCreateSession({ otherUserId: item.userId })
    router.push({ path: '/chat', query: { sessionId: res.data.id } })
  } catch (error) {
    ElMessage.error('打开私聊失败')
  }
}

const viewDetail = (item) => {
  router.push(`/group-activity/${item.id}`)
}

onMounted(() => {
  loadItems()
})

// 监听路由变化，确保切换页面时重新加载数据
watch(() => route.path, (newPath) => {
  if (newPath === '/group-activity') {
    current.value = 1
    activeCategory.value = 'all'
    loadItems()
  }
})
</script>

<style scoped>
.group-activity-page {
  padding: 20px 0;
  width: 100%;
  box-sizing: border-box;
}

.action-bar {
  margin-bottom: 20px;
}

.item-card {
  cursor: pointer;
  margin-bottom: 20px;
  transition: box-shadow 0.3s;
  height: 100%;
  display: flex;
  flex-direction: column;
}

.item-card:hover {
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.15);
}

.item-image {
  margin-bottom: 10px;
}

.no-image {
  width: 100%;
  height: 200px;
  background: #f5f7fa;
  display: flex;
  align-items: center;
  justify-content: center;
  color: #909399;
}

.item-info {
  flex: 1;
  display: flex;
  flex-direction: column;
}

.item-info h4 {
  margin: 10px 0 5px 0;
  font-size: 16px;
  color: #303133;
  overflow: hidden;
  text-overflow: ellipsis;
  display: -webkit-box;
  -webkit-line-clamp: 1;
  -webkit-box-orient: vertical;
}

.item-header {
  display: flex;
  justify-content: space-between;
  align-items: flex-start;
  gap: 8px;
  margin-bottom: 8px;
}

.item-tags {
  display: flex;
  gap: 5px;
  flex-wrap: wrap;
}

.item-description {
  color: #909399;
  font-size: 12px;
  margin-bottom: 10px;
  overflow: hidden;
  text-overflow: ellipsis;
  display: -webkit-box;
  -webkit-line-clamp: 2;
  -webkit-box-orient: vertical;
  flex: 1;
}

.item-meta {
  display: flex;
  flex-direction: column;
  gap: 5px;
  margin-bottom: 10px;
  font-size: 12px;
  color: #909399;
}

.item-footer {
  display: flex;
  flex-direction: column;
  gap: 8px;
  padding-top: 10px;
  border-top: 1px solid #f0f0f0;
  margin-top: auto;
}

.item-time {
  font-size: 12px;
  color: #909399;
}

.item-actions {
  display: flex;
  gap: 5px;
  flex-wrap: wrap;
}


@media (max-width: 1200px) {
  .group-activity-page :deep(.el-col) {
    width: 25% !important;
  }
}

@media (max-width: 992px) {
  .group-activity-page :deep(.el-col) {
    width: 33.333% !important;
  }
}

@media (max-width: 768px) {
  .group-activity-page {
    padding: 10px;
  }
  
  .group-activity-page :deep(.el-col) {
    width: 50% !important;
  }
}

@media (max-width: 576px) {
  .group-activity-page :deep(.el-col) {
    width: 100% !important;
  }
}
</style>
