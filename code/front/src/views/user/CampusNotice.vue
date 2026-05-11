<template>
  <div class="campus-notice-page">
    <el-tabs v-model="activeTab" @tab-change="handleTabChange">
      <el-tab-pane label="通知" name="notice">
        <div v-if="showDetail && currentNotice">
          <el-card>
            <template #header>
              <div class="detail-header">
                <el-button @click="showDetail = false" type="text" icon="ArrowLeft">返回列表</el-button>
                <h2 style="margin: 0">{{ currentNotice.title }}</h2>
              </div>
            </template>
            <div v-if="currentNotice.imageUrl" style="margin: 20px 0">
              <el-image :src="currentNotice.imageUrl" style="max-width: 100%" />
            </div>
            <div v-if="currentNotice.content" class="notice-detail-content" v-html="currentNotice.content"></div>
            <div v-if="currentNotice.fileUrl" style="margin: 20px 0">
              <el-link :href="currentNotice.fileUrl" target="_blank" type="primary">下载文件</el-link>
            </div>
            <el-divider />
            <div class="notice-meta">
              <span>发布时间：{{ formatDateTime(currentNotice.createTime) }}</span>
              <span v-if="currentNotice.updateTime !== currentNotice.createTime">
                更新时间：{{ formatDateTime(currentNotice.updateTime) }}
              </span>
            </div>
            <el-divider />
            <!-- 评论区域 -->
            <div class="comment-section">
              <h3>评论</h3>
              <div v-if="userStore.isLogin" class="comment-input">
                <MentionTextarea
                  v-model="commentContent"
                  :rows="3"
                  placeholder="请输入评论内容（输入@符号可搜索并@用户）"
                  maxlength="500"
                  show-word-limit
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
                <el-button
                  type="primary"
                  style="margin-top: 10px"
                  @click="handleAddComment"
                  :disabled="!commentContent.trim()"
                >
                  发表评论
                </el-button>
              </div>
              <div v-else class="login-tip">
                <el-alert
                  title="请先登录后再发表评论"
                  type="info"
                  :closable="false"
                  show-icon
                />
              </div>
              <div class="comment-list" v-loading="commentLoading">
                <div v-for="comment in comments" :key="comment.id" class="comment-item">
                  <div class="comment-header">
                    <span class="comment-author">
                      {{ comment.isAnonymous === 1 ? '匿名用户' : (comment.user?.nickname || '未知用户') }}
                    </span>
                    <div style="display: flex; align-items: center; gap: 10px;">
                      <span class="comment-time">{{ formatDateTime(comment.createTime) }}</span>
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
                <el-empty v-if="!commentLoading && comments.length === 0" description="暂无评论" />
              </div>
              <el-pagination
                v-if="commentTotal > 0"
                v-model:current-page="commentCurrent"
                v-model:page-size="commentSize"
                :total="commentTotal"
                @current-change="loadComments"
                small
                style="margin-top: 20px; justify-content: center"
              />
            </div>
          </el-card>
        </div>
        <div v-else>
          <div v-loading="loading" class="notice-list">
            <el-card
              v-for="notice in notices"
              :key="notice.id"
              class="notice-card"
              @click="viewDetail(notice)"
            >
              <div class="notice-item">
                <h3 class="notice-title">{{ notice.title }}</h3>
                <div class="notice-content" v-html="getContentPreview(notice.content)"></div>
                <div class="notice-footer">
                  <span class="notice-time">{{ formatDateTime(notice.createTime) }}</span>
                  <el-button type="primary" text @click.stop="viewDetail(notice)">查看详情</el-button>
                </div>
              </div>
            </el-card>
            <el-empty v-if="!loading && notices.length === 0" description="暂无通知" />
          </div>
          <el-pagination
            v-if="total > 0"
            v-model:current-page="current"
            v-model:page-size="size"
            :total="total"
            @current-change="loadNotices"
            style="margin-top: 20px; justify-content: center"
          />
        </div>
      </el-tab-pane>
      <el-tab-pane label="校历" name="calendar">
        <div v-if="showDetail && currentNotice">
          <el-card>
            <template #header>
              <div class="detail-header">
                <el-button @click="showDetail = false" type="text" icon="ArrowLeft">返回列表</el-button>
                <h2 style="margin: 0">{{ currentNotice.title }}</h2>
              </div>
            </template>
            <div v-if="currentNotice.imageUrl" style="margin: 20px 0">
              <el-image :src="currentNotice.imageUrl" style="max-width: 100%" />
            </div>
            <div v-if="currentNotice.content" class="notice-detail-content" v-html="currentNotice.content"></div>
            <div v-if="currentNotice.fileUrl" style="margin: 20px 0">
              <el-link :href="currentNotice.fileUrl" target="_blank" type="primary">下载文件</el-link>
            </div>
            <el-divider />
            <div class="notice-meta">
              <span>发布时间：{{ formatDateTime(currentNotice.createTime) }}</span>
              <span v-if="currentNotice.updateTime !== currentNotice.createTime">
                更新时间：{{ formatDateTime(currentNotice.updateTime) }}
              </span>
            </div>
            <el-divider />
            <!-- 评论区域 -->
            <div class="comment-section">
              <h3>评论</h3>
              <div v-if="userStore.isLogin" class="comment-input">
                <MentionTextarea
                  v-model="commentContent"
                  :rows="3"
                  placeholder="请输入评论内容（输入@符号可搜索并@用户）"
                  maxlength="500"
                  show-word-limit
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
                <el-button
                  type="primary"
                  style="margin-top: 10px"
                  @click="handleAddComment"
                  :disabled="!commentContent.trim()"
                >
                  发表评论
                </el-button>
              </div>
              <div v-else class="login-tip">
                <el-alert
                  title="请先登录后再发表评论"
                  type="info"
                  :closable="false"
                  show-icon
                />
              </div>
              <div class="comment-list" v-loading="commentLoading">
                <div v-for="comment in comments" :key="comment.id" class="comment-item">
                  <div class="comment-header">
                    <span class="comment-author">
                      {{ comment.isAnonymous === 1 ? '匿名用户' : (comment.user?.nickname || '未知用户') }}
                    </span>
                    <div style="display: flex; align-items: center; gap: 10px;">
                      <span class="comment-time">{{ formatDateTime(comment.createTime) }}</span>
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
                <el-empty v-if="!commentLoading && comments.length === 0" description="暂无评论" />
              </div>
              <el-pagination
                v-if="commentTotal > 0"
                v-model:current-page="commentCurrent"
                v-model:page-size="commentSize"
                :total="commentTotal"
                @current-change="loadComments"
                small
                style="margin-top: 20px; justify-content: center"
              />
            </div>
          </el-card>
        </div>
        <div v-else>
          <div v-loading="loading" class="notice-list">
            <el-card
              v-for="notice in notices"
              :key="notice.id"
              class="notice-card"
              @click="viewDetail(notice)"
            >
              <div class="notice-item">
                <h3 class="notice-title">{{ notice.title }}</h3>
                <div class="notice-content" v-html="getContentPreview(notice.content)"></div>
                <div class="notice-footer">
                  <span class="notice-time">{{ formatDateTime(notice.createTime) }}</span>
                  <el-button type="primary" text @click.stop="viewDetail(notice)">查看详情</el-button>
                </div>
              </div>
            </el-card>
            <el-empty v-if="!loading && notices.length === 0" description="暂无校历信息" />
          </div>
          <el-pagination
            v-if="total > 0"
            v-model:current-page="current"
            v-model:page-size="size"
            :total="total"
            @current-change="loadNoticesByType"
            style="margin-top: 20px; justify-content: center"
          />
        </div>
      </el-tab-pane>
      <el-tab-pane label="校车时间" name="bus">
        <div v-if="showDetail && currentNotice">
          <el-card>
            <template #header>
              <div class="detail-header">
                <el-button @click="showDetail = false" type="text" icon="ArrowLeft">返回列表</el-button>
                <h2 style="margin: 0">{{ currentNotice.title }}</h2>
              </div>
            </template>
            <div v-if="currentNotice.imageUrl" style="margin: 20px 0">
              <el-image :src="currentNotice.imageUrl" style="max-width: 100%" />
            </div>
            <div v-if="currentNotice.content" class="notice-detail-content" v-html="currentNotice.content"></div>
            <div v-if="currentNotice.fileUrl" style="margin: 20px 0">
              <el-link :href="currentNotice.fileUrl" target="_blank" type="primary">下载文件</el-link>
            </div>
            <el-divider />
            <div class="notice-meta">
              <span>发布时间：{{ formatDateTime(currentNotice.createTime) }}</span>
              <span v-if="currentNotice.updateTime !== currentNotice.createTime">
                更新时间：{{ formatDateTime(currentNotice.updateTime) }}
              </span>
            </div>
            <el-divider />
            <!-- 评论区域 -->
            <div class="comment-section">
              <h3>评论</h3>
              <div v-if="userStore.isLogin" class="comment-input">
                <MentionTextarea
                  v-model="commentContent"
                  :rows="3"
                  placeholder="请输入评论内容（输入@符号可搜索并@用户）"
                  maxlength="500"
                  show-word-limit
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
                <el-button
                  type="primary"
                  style="margin-top: 10px"
                  @click="handleAddComment"
                  :disabled="!commentContent.trim()"
                >
                  发表评论
                </el-button>
              </div>
              <div v-else class="login-tip">
                <el-alert
                  title="请先登录后再发表评论"
                  type="info"
                  :closable="false"
                  show-icon
                />
              </div>
              <div class="comment-list" v-loading="commentLoading">
                <div v-for="comment in comments" :key="comment.id" class="comment-item">
                  <div class="comment-header">
                    <span class="comment-author">
                      {{ comment.isAnonymous === 1 ? '匿名用户' : (comment.user?.nickname || '未知用户') }}
                    </span>
                    <div style="display: flex; align-items: center; gap: 10px;">
                      <span class="comment-time">{{ formatDateTime(comment.createTime) }}</span>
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
                <el-empty v-if="!commentLoading && comments.length === 0" description="暂无评论" />
              </div>
              <el-pagination
                v-if="commentTotal > 0"
                v-model:current-page="commentCurrent"
                v-model:page-size="commentSize"
                :total="commentTotal"
                @current-change="loadComments"
                small
                style="margin-top: 20px; justify-content: center"
              />
            </div>
          </el-card>
        </div>
        <div v-else>
          <div v-loading="loading" class="notice-list">
            <el-card
              v-for="notice in notices"
              :key="notice.id"
              class="notice-card"
              @click="viewDetail(notice)"
            >
              <div class="notice-item">
                <h3 class="notice-title">{{ notice.title }}</h3>
                <div class="notice-content" v-html="getContentPreview(notice.content)"></div>
                <div class="notice-footer">
                  <span class="notice-time">{{ formatDateTime(notice.createTime) }}</span>
                  <el-button type="primary" text @click.stop="viewDetail(notice)">查看详情</el-button>
                </div>
              </div>
            </el-card>
            <el-empty v-if="!loading && notices.length === 0" description="暂无校车时间信息" />
          </div>
          <el-pagination
            v-if="total > 0"
            v-model:current-page="current"
            v-model:page-size="size"
            :total="total"
            @current-change="loadNoticesByType"
            style="margin-top: 20px; justify-content: center"
          />
        </div>
      </el-tab-pane>
      <el-tab-pane label="校园地图" name="map">
        <div v-if="showDetail && currentNotice">
          <el-card>
            <template #header>
              <div class="detail-header">
                <el-button @click="showDetail = false" type="text" icon="ArrowLeft">返回列表</el-button>
                <h2 style="margin: 0">{{ currentNotice.title }}</h2>
              </div>
            </template>
            <div v-if="currentNotice.imageUrl" style="margin: 20px 0">
              <el-image :src="currentNotice.imageUrl" style="max-width: 100%" />
            </div>
            <div v-if="currentNotice.content" class="notice-detail-content" v-html="currentNotice.content"></div>
            <div v-if="currentNotice.fileUrl" style="margin: 20px 0">
              <el-link :href="currentNotice.fileUrl" target="_blank" type="primary">下载文件</el-link>
            </div>
            <el-divider />
            <div class="notice-meta">
              <span>发布时间：{{ formatDateTime(currentNotice.createTime) }}</span>
              <span v-if="currentNotice.updateTime !== currentNotice.createTime">
                更新时间：{{ formatDateTime(currentNotice.updateTime) }}
              </span>
            </div>
            <el-divider />
            <!-- 评论区域 -->
            <div class="comment-section">
              <h3>评论</h3>
              <div v-if="userStore.isLogin" class="comment-input">
                <MentionTextarea
                  v-model="commentContent"
                  :rows="3"
                  placeholder="请输入评论内容（输入@符号可搜索并@用户）"
                  maxlength="500"
                  show-word-limit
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
                <el-button
                  type="primary"
                  style="margin-top: 10px"
                  @click="handleAddComment"
                  :disabled="!commentContent.trim()"
                >
                  发表评论
                </el-button>
              </div>
              <div v-else class="login-tip">
                <el-alert
                  title="请先登录后再发表评论"
                  type="info"
                  :closable="false"
                  show-icon
                />
              </div>
              <div class="comment-list" v-loading="commentLoading">
                <div v-for="comment in comments" :key="comment.id" class="comment-item">
                  <div class="comment-header">
                    <span class="comment-author">
                      {{ comment.isAnonymous === 1 ? '匿名用户' : (comment.user?.nickname || '未知用户') }}
                    </span>
                    <div style="display: flex; align-items: center; gap: 10px;">
                      <span class="comment-time">{{ formatDateTime(comment.createTime) }}</span>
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
                <el-empty v-if="!commentLoading && comments.length === 0" description="暂无评论" />
              </div>
              <el-pagination
                v-if="commentTotal > 0"
                v-model:current-page="commentCurrent"
                v-model:page-size="commentSize"
                :total="commentTotal"
                @current-change="loadComments"
                small
                style="margin-top: 20px; justify-content: center"
              />
            </div>
          </el-card>
        </div>
        <div v-else>
          <div v-loading="loading" class="notice-list">
            <el-card
              v-for="notice in notices"
              :key="notice.id"
              class="notice-card"
              @click="viewDetail(notice)"
            >
              <div class="notice-item">
                <h3 class="notice-title">{{ notice.title }}</h3>
                <div class="notice-content" v-html="getContentPreview(notice.content)"></div>
                <div class="notice-footer">
                  <span class="notice-time">{{ formatDateTime(notice.createTime) }}</span>
                  <el-button type="primary" text @click.stop="viewDetail(notice)">查看详情</el-button>
                </div>
              </div>
            </el-card>
            <el-empty v-if="!loading && notices.length === 0" description="暂无校园地图信息" />
          </div>
          <el-pagination
            v-if="total > 0"
            v-model:current-page="current"
            v-model:page-size="size"
            :total="total"
            @current-change="loadNoticesByType"
            style="margin-top: 20px; justify-content: center"
          />
        </div>
      </el-tab-pane>
    </el-tabs>
  </div>
</template>

<script setup>
import { ref, computed, onMounted, watch } from 'vue'
import { useRoute } from 'vue-router'
import { campusNoticeApi, commentApi } from '@/api'
import { useUserStore } from '@/store/user'
import { ElMessage, ElMessageBox } from 'element-plus'
import { formatDateTime } from '@/utils/formatTime'
import MentionTextarea from '@/components/MentionTextarea.vue'

const route = useRoute()
const userStore = useUserStore()

const activeTab = ref('notice')
const currentNotice = ref(null)
const showDetail = ref(false)
const notices = ref([])
const loading = ref(false)
const current = ref(1)
const size = ref(10)
const total = ref(0)
const commentContent = ref('')
const commentIsAnonymous = ref(0) // 0-实名，1-匿名
const comments = ref([])
const commentLoading = ref(false)
const commentCurrent = ref(1)
const commentSize = ref(10)
const commentTotal = ref(0)

const noticeType = computed(() => {
  if (activeTab.value === 'calendar') return 1
  if (activeTab.value === 'bus') return 2
  if (activeTab.value === 'map') return 3
  if (activeTab.value === 'notice') return 4
  return 1
})

// 获取内容预览（去除HTML标签，截取前100字）
const getContentPreview = (content) => {
  if (!content) return ''
  const text = content.replace(/<[^>]*>/g, '')
  return text.length > 100 ? text.substring(0, 100) + '...' : text
}

// 加载通知列表
const loadNotices = async () => {
  loading.value = true
  try {
    const res = await campusNoticeApi.getNotices({
      current: current.value,
      size: size.value
    })
    notices.value = res.data?.records || []
    total.value = res.data?.total || 0
  } catch (error) {
    console.error('加载通知列表失败', error)
    notices.value = []
    total.value = 0
  } finally {
    loading.value = false
  }
}

// 查看详情
const viewDetail = async (notice) => {
  try {
    const res = await campusNoticeApi.getById(notice.id)
    currentNotice.value = res.data
    showDetail.value = true
    commentCurrent.value = 1
    commentTotal.value = 0
    comments.value = []
    if (currentNotice.value) {
      loadComments()
    }
  } catch (error) {
    ElMessage.error('加载详情失败')
  }
}

// 按类型加载列表
const loadNoticesByType = async () => {
  loading.value = true
  try {
    const type = noticeType.value
    const res = await campusNoticeApi.getListByType({
      type: type,
      current: current.value,
      size: size.value
    })
    notices.value = res.data?.records || []
    total.value = res.data?.total || 0
  } catch (error) {
    console.error('加载列表失败', error)
    notices.value = []
    total.value = 0
  } finally {
    loading.value = false
  }
}

const loadComments = async () => {
  if (!currentNotice.value) return
  commentLoading.value = true
  try {
    const res = await commentApi.pageByRelated({
      relatedId: currentNotice.value.id,
      relatedType: 'campus_notice',
      current: commentCurrent.value,
      size: commentSize.value
    })
    comments.value = res.data?.records || []
    commentTotal.value = res.data?.total || 0
  } catch (error) {
    console.error('加载评论失败', error)
    comments.value = []
    commentTotal.value = 0
  } finally {
    commentLoading.value = false
  }
}

const handleAddComment = async () => {
  if (!commentContent.value.trim()) {
    ElMessage.warning('请输入评论内容')
    return
  }
  if (!currentNotice.value) {
    ElMessage.warning('公告不存在')
    return
  }
  try {
    await commentApi.add({
      relatedId: currentNotice.value.id,
      relatedType: 'campus_notice',
      content: commentContent.value.trim(),
      isAnonymous: commentIsAnonymous.value
    })
    ElMessage.success('评论成功')
    commentContent.value = ''
    commentIsAnonymous.value = 0 // 重置为默认值
    commentCurrent.value = 1
    loadComments()
  } catch (error) {
    ElMessage.error(error.response?.data?.message || '评论失败')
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

const handleTabChange = () => {
  currentNotice.value = null
  showDetail.value = false
  comments.value = []
  commentCurrent.value = 1
  commentTotal.value = 0
  commentContent.value = ''
  commentIsAnonymous.value = 0 // 重置匿名选项
  current.value = 1
  if (activeTab.value === 'notice') {
    loadNotices()
  } else {
    loadNoticesByType()
  }
}

// 监听路由变化，确保切换页面时重新加载数据
watch(() => route.path, (newPath, oldPath) => {
  if (newPath === '/campus-notice' && newPath !== oldPath) {
    activeTab.value = 'notice'
    currentNotice.value = null
    showDetail.value = false
    comments.value = []
    commentCurrent.value = 1
    commentTotal.value = 0
    commentContent.value = ''
    commentIsAnonymous.value = 0 // 重置匿名选项
    current.value = 1
    loadNotices()
  }
}, { immediate: true })

onMounted(() => {
  if (activeTab.value === 'notice') {
    loadNotices()
  } else {
    loadNoticesByType()
  }
})
</script>

<style scoped>
.campus-notice-page {
  padding: 20px 0;
  width: 100%;
  box-sizing: border-box;
}

.detail-header {
  display: flex;
  align-items: center;
  gap: 10px;
}

.notice-list {
  display: flex;
  flex-direction: column;
  gap: 15px;
}

.notice-card {
  cursor: pointer;
  transition: box-shadow 0.3s;
}

.notice-card:hover {
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.15);
}

.notice-item {
  padding: 10px 0;
}

.notice-title {
  margin: 0 0 10px 0;
  font-size: 18px;
  font-weight: 600;
  color: #303133;
}

.notice-content {
  color: #606266;
  line-height: 1.6;
  margin-bottom: 10px;
  overflow: hidden;
  text-overflow: ellipsis;
  display: -webkit-box;
  -webkit-line-clamp: 3;
  -webkit-box-orient: vertical;
}

.notice-footer {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-top: 10px;
}

.notice-time {
  font-size: 12px;
  color: #909399;
}

.notice-meta {
  display: flex;
  gap: 20px;
  font-size: 14px;
  color: #909399;
}

.comment-section {
  margin-top: 20px;
}

.comment-section h3 {
  margin-bottom: 15px;
  font-size: 18px;
  color: #303133;
}

.comment-input {
  margin-bottom: 20px;
}

.login-tip {
  margin-bottom: 20px;
}

.comment-list {
  margin-top: 20px;
}

.comment-item {
  padding: 15px;
  border-bottom: 1px solid #f0f0f0;
}

.comment-item:last-child {
  border-bottom: none;
}

.comment-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 10px;
}

.comment-author {
  font-weight: 500;
  color: #409eff;
}

.comment-time {
  font-size: 12px;
  color: #909399;
}

.comment-content {
  color: #606266;
  line-height: 1.6;
  white-space: pre-wrap;
  word-break: break-word;
}

/* 详情页内容样式优化 */
.notice-detail-content {
  margin: 20px 0;
  line-height: 1.8;
  color: #303133;
  word-break: break-word;
  white-space: pre-wrap;
}

/* 优化HTML内容展示 */
.notice-detail-content :deep(p) {
  margin: 10px 0;
  line-height: 1.8;
}

.notice-detail-content :deep(br) {
  line-height: 1.8;
}

.notice-detail-content :deep(div) {
  margin: 5px 0;
}

.notice-detail-content :deep(ul),
.notice-detail-content :deep(ol) {
  margin: 10px 0;
  padding-left: 30px;
}

.notice-detail-content :deep(li) {
  margin: 5px 0;
  line-height: 1.8;
}

.notice-detail-content :deep(h1),
.notice-detail-content :deep(h2),
.notice-detail-content :deep(h3),
.notice-detail-content :deep(h4),
.notice-detail-content :deep(h5),
.notice-detail-content :deep(h6) {
  margin: 15px 0 10px 0;
  font-weight: 600;
}

.notice-detail-content :deep(img) {
  max-width: 100%;
  height: auto;
  margin: 10px 0;
  border-radius: 4px;
}

.notice-detail-content :deep(table) {
  width: 100%;
  border-collapse: collapse;
  margin: 15px 0;
}

.notice-detail-content :deep(table td),
.notice-detail-content :deep(table th) {
  border: 1px solid #e4e7ed;
  padding: 8px 12px;
  text-align: left;
}

.notice-detail-content :deep(table th) {
  background-color: #f5f7fa;
  font-weight: 600;
}
</style>
