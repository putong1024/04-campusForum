<template>
  <div class="lost-found-page">
      <el-tabs v-model="activeTab" @tab-change="handleTabChange">
        <el-tab-pane label="失物信息" name="lost">
          <div class="action-bar">
            <el-button type="primary" @click="showPublishDialog = true">发布失物信息</el-button>
          </div>
          <div v-loading="loading">
            <el-row :gutter="20" v-if="items && items.length > 0">
              <el-col v-for="item in items" :key="item.id" :span="6">
                <el-card class="item-card" @click="viewDetail(item)">
                  <div class="item-image" @click.stop="viewDetail(item)">
                    <el-image
                      v-if="getFirstImage(item.images)"
                      :src="getFirstImage(item.images)"
                      fit="cover"
                      :preview-src-list="getImageList(item.images)"
                      :lazy="true"
                      style="width: 100%; height: 200px"
                    />
                    <div v-else class="no-image">暂无图片</div>
                  </div>
                  <div class="item-info">
                    <div class="item-header" @click.stop>
                      <h4>{{ item.itemName }}</h4>
                      <div>
                        <el-tag v-if="item.status === 2" type="success" size="small">已找回</el-tag>
                        <el-tag v-else-if="item.status === 3" type="info" size="small">已下架</el-tag>
                        <el-tag v-else type="danger" size="small">失物</el-tag>
                      </div>
                    </div>
                    <p class="item-location">丢失地点：{{ item.location }}</p>
                    <p class="item-description">{{ item.description }}</p>
                    <div class="item-footer" @click.stop>
                      <span class="item-time">{{ formatDateTime(item.createTime) }}</span>
                      <div class="item-actions">
                        <div v-if="isMyItem(item)">
                          <el-button size="small" @click="handleEdit(item)">编辑</el-button>
                          <el-button v-if="item.status === 1" size="small" @click="handleHide(item)">隐藏</el-button>
                          <el-button v-else-if="item.status === 3" size="small" @click="handleShow(item)">展示</el-button>
                          <el-button size="small" type="danger" @click="handleDelete(item)">删除</el-button>
                        </div>
                        <div v-else-if="userStore.isLogin && item.userId">
                          <el-button size="small" type="success" @click.stop="handleChat(item)">
                            <el-icon><ChatLineRound /></el-icon>
                            私聊
                          </el-button>
                          <el-button v-if="item.contact" size="small" type="primary" @click.stop="handleContact(item)">
                            <el-icon><Phone /></el-icon>
                            联系
                          </el-button>
                        </div>
                      </div>
                    </div>
                  </div>
                </el-card>
              </el-col>
            </el-row>
            <el-empty v-else-if="!loading" description="暂无失物信息" />
          </div>
          <el-pagination
            v-model:current-page="current"
            v-model:page-size="size"
            :total="total"
            @current-change="loadItems"
            style="margin-top: 20px; justify-content: center"
          />
        </el-tab-pane>
        <el-tab-pane label="招领信息" name="found">
          <div class="action-bar">
            <el-button type="primary" @click="showPublishDialog = true">发布招领信息</el-button>
          </div>
          <div v-loading="loading">
            <el-row :gutter="20" v-if="items && items.length > 0">
              <el-col v-for="item in items" :key="item.id" :span="6">
                <el-card class="item-card" @click="viewDetail(item)">
                  <div class="item-image" @click.stop="viewDetail(item)">
                    <el-image
                      v-if="getFirstImage(item.images)"
                      :src="getFirstImage(item.images)"
                      fit="cover"
                      :preview-src-list="getImageList(item.images)"
                      :lazy="true"
                      style="width: 100%; height: 200px"
                    />
                    <div v-else class="no-image">暂无图片</div>
                  </div>
                  <div class="item-info">
                    <div class="item-header" @click.stop>
                      <h4>{{ item.itemName }}</h4>
                      <div>
                        <el-tag v-if="item.status === 2" type="success" size="small">已找回</el-tag>
                        <el-tag v-else-if="item.status === 3" type="info" size="small">已下架</el-tag>
                        <el-tag v-else type="success" size="small">招领</el-tag>
                      </div>
                    </div>
                    <p class="item-location">拾取地点：{{ item.location }}</p>
                    <p class="item-description">{{ item.description }}</p>
                    <div class="item-footer" @click.stop>
                      <span class="item-time">{{ formatDateTime(item.createTime) }}</span>
                      <div class="item-actions">
                        <div v-if="isMyItem(item)">
                          <el-button size="small" @click="handleEdit(item)">编辑</el-button>
                          <el-button v-if="item.status === 1" size="small" @click="handleHide(item)">隐藏</el-button>
                          <el-button v-else-if="item.status === 3" size="small" @click="handleShow(item)">展示</el-button>
                          <el-button size="small" type="danger" @click="handleDelete(item)">删除</el-button>
                        </div>
                        <div v-else-if="userStore.isLogin && item.userId">
                          <el-button size="small" type="success" @click.stop="handleChat(item)">
                            <el-icon><ChatLineRound /></el-icon>
                            私聊
                          </el-button>
                          <el-button v-if="item.contact" size="small" type="primary" @click.stop="handleContact(item)">
                            <el-icon><Phone /></el-icon>
                            联系
                          </el-button>
                        </div>
                      </div>
                    </div>
                  </div>
                </el-card>
              </el-col>
            </el-row>
            <el-empty v-else-if="!loading" description="暂无招领信息" />
          </div>
          <el-pagination
            v-model:current-page="current"
            v-model:page-size="size"
            :total="total"
            @current-change="loadItems"
            style="margin-top: 20px; justify-content: center"
          />
        </el-tab-pane>
      </el-tabs>

      <!-- 编辑对话框 -->
      <el-dialog v-model="showEditDialog" :title="activeTab === 'lost' ? '编辑失物信息' : '编辑招领信息'" width="700px">
        <el-form :model="form" label-width="100px">
          <el-form-item label="物品名称" required>
            <el-input v-model="form.itemName" />
          </el-form-item>
          <el-form-item label="地点" required>
            <el-input v-model="form.location" />
          </el-form-item>
          <el-form-item label="描述">
            <el-input v-model="form.description" type="textarea" :rows="4" />
          </el-form-item>
          <el-form-item label="图片/视频">
            <image-upload v-model="form.images" :max-count="9" />
          </el-form-item>
          <el-form-item label="联系方式">
            <el-input v-model="form.contact" />
          </el-form-item>
        </el-form>
        <template #footer>
          <el-button @click="showEditDialog = false">取消</el-button>
          <el-button type="primary" @click="handleUpdate" :loading="publishLoading">保存</el-button>
        </template>
      </el-dialog>

      <!-- 发布对话框 -->
      <el-dialog v-model="showPublishDialog" :title="activeTab === 'lost' ? '发布失物信息' : '发布招领信息'" width="700px">
        <el-form :model="form" label-width="100px">
          <el-form-item label="物品名称" required>
            <el-input v-model="form.itemName" />
          </el-form-item>
          <el-form-item label="地点" required>
            <el-input v-model="form.location" />
          </el-form-item>
          <el-form-item label="描述">
            <el-input v-model="form.description" type="textarea" :rows="4" />
          </el-form-item>
          <el-form-item label="图片/视频">
            <image-upload v-model="form.images" :max-count="9" />
            <div style="margin-top: 10px; color: #909399; font-size: 12px;">
              支持上传图片和视频，最多9个文件
            </div>
          </el-form-item>
          <el-form-item label="联系方式">
            <el-input v-model="form.contact" />
          </el-form-item>
        </el-form>
        <template #footer>
          <el-button @click="showPublishDialog = false">取消</el-button>
          <el-button type="primary" @click="handlePublish" :loading="publishLoading">发布</el-button>
        </template>
      </el-dialog>
    </div>
</template>

<script setup>
import { ref, reactive, onMounted, computed } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { useUserStore } from '@/store/user'
import { lostFoundApi, chatApi } from '@/api'
import { ElMessage, ElMessageBox } from 'element-plus'
import { ChatLineRound, Phone } from '@element-plus/icons-vue'
import ImageUpload from '@/components/ImageUpload.vue'

const route = useRoute()
const router = useRouter()
const userStore = useUserStore()
const activeTab = ref('lost')
const items = ref([])
const current = ref(1)
const size = ref(10)
const total = ref(0)
const showPublishDialog = ref(false)
const showEditDialog = ref(false)
const editingItem = ref(null)
const loading = ref(false)
const publishLoading = ref(false)

const form = reactive({
  itemName: '',
  location: '',
  description: '',
  contact: '',
  images: []
})

import { formatDateTime } from '@/utils/formatTime'

const isMyItem = (item) => {
  if (!userStore.isLogin || !userStore.userInfo) return false
  return item.userId === userStore.userInfo.id
}

const getFirstImage = (images) => {
  if (!images) return null
  try {
    const imgList = typeof images === 'string' ? JSON.parse(images) : images
    return imgList && imgList.length > 0 ? imgList[0] : null
  } catch {
    return null
  }
}

const getImageList = (images) => {
  if (!images) return []
  try {
    const imgList = typeof images === 'string' ? JSON.parse(images) : images
    return Array.isArray(imgList) ? imgList : []
  } catch {
    return []
  }
}

const loadItems = async () => {
  loading.value = true
  try {
    const api = activeTab.value === 'lost' ? lostFoundApi.getLostPage : lostFoundApi.getFoundPage
    const res = await api({ current: current.value, size: size.value })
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

const handleTabChange = () => {
  current.value = 1
  loadItems()
}

const handlePublish = async () => {
  if (!form.itemName || !form.location) {
    ElMessage.warning('请填写必填项')
    return
  }
  publishLoading.value = true
  try {
    await lostFoundApi.publish({
      ...form,
      type: activeTab.value === 'lost' ? 1 : 2,
      images: form.images && form.images.length > 0 ? JSON.stringify(form.images) : null
    })
    ElMessage.success('发布成功')
    showPublishDialog.value = false
    Object.assign(form, { itemName: '', location: '', description: '', contact: '', images: [] })
    loadItems()
  } catch (error) {
    ElMessage.error('发布失败')
  } finally {
    publishLoading.value = false
  }
}

const viewDetail = (item) => {
  router.push(`/lost-found/${item.id}`)
}

const handleEdit = (item) => {
  editingItem.value = item
  Object.assign(form, {
    itemName: item.itemName,
    location: item.location,
    description: item.description,
    contact: item.contact,
    images: item.images ? (typeof item.images === 'string' ? JSON.parse(item.images) : item.images) : []
  })
  showEditDialog.value = true
}

const handleUpdate = async () => {
  if (!form.itemName || !form.location) {
    ElMessage.warning('请填写必填项')
    return
  }
  publishLoading.value = true
  try {
    await lostFoundApi.update({
      id: editingItem.value.id,
      ...form,
      images: form.images && form.images.length > 0 ? JSON.stringify(form.images) : null
    })
    ElMessage.success('更新成功')
    showEditDialog.value = false
    editingItem.value = null
    Object.assign(form, { itemName: '', location: '', description: '', contact: '', images: [] })
    loadItems()
  } catch (error) {
    ElMessage.error('更新失败')
  } finally {
    publishLoading.value = false
  }
}

const handleDelete = async (item) => {
  try {
    await ElMessageBox.confirm('确定要删除吗？', '确认删除', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    })
    await lostFoundApi.delete(item.id)
    ElMessage.success('删除成功')
    loadItems()
  } catch (error) {
    if (error !== 'cancel') {
      ElMessage.error('删除失败')
    }
  }
}

const handleHide = async (item) => {
  try {
    await lostFoundApi.hide(item.id)
    ElMessage.success('已隐藏')
    loadItems()
  } catch (error) {
    ElMessage.error('操作失败')
  }
}

const handleShow = async (item) => {
  try {
    await lostFoundApi.show(item.id)
    ElMessage.success('已展示')
    loadItems()
  } catch (error) {
    ElMessage.error('操作失败')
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

// 联系
const handleContact = (item) => {
  if (item && item.contact) {
    ElMessageBox.alert(`联系方式：${item.contact}`, '联系方式', {
      confirmButtonText: '确定'
    })
  } else {
    ElMessage.warning('该用户未提供联系方式')
  }
}

onMounted(() => {
  if (!userStore.isLogin) {
    ElMessage.warning('请先登录')
    return
  }
  loadItems()
})
</script>

<style scoped>
.lost-found-page {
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

.item-image :deep(.el-image__inner) {
  object-position: center;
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

.item-location {
  color: #909399;
  font-size: 12px;
  margin-bottom: 8px;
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
  .lost-found-page :deep(.el-col) {
    width: 25% !important;
  }
}

@media (max-width: 992px) {
  .lost-found-page :deep(.el-col) {
    width: 33.333% !important;
  }
}

@media (max-width: 768px) {
  .lost-found-page {
    padding: 10px;
  }
  
  .lost-found-page :deep(.el-col) {
    width: 50% !important;
  }
}

@media (max-width: 576px) {
  .lost-found-page :deep(.el-col) {
    width: 100% !important;
  }
}
</style>
