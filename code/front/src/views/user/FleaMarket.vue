<template>
  <div class="flea-market-page">
      <div class="action-bar">
        <el-input
          v-model="keyword"
          placeholder="搜索物品"
          style="width: 300px"
          @keyup.enter="loadItems"
        >
          <template #append>
            <el-button @click="loadItems">搜索</el-button>
          </template>
        </el-input>
        <el-button type="primary" @click="showPublishDialog = true">发布物品</el-button>
      </div>
      <div v-loading="loading">
        <el-row :gutter="20" v-if="items && items.length > 0">
          <el-col v-for="item in items" :key="item.id" :span="6">
            <el-card class="item-card">
              <div class="item-image" @click="viewDetail(item)">
                <el-image
                  v-if="getFirstImage(item.images)"
                  :src="getFirstImage(item.images)"
                  fit="cover"
                  style="width: 100%; height: 200px"
                />
                <div v-else class="no-image">暂无图片</div>
              </div>
              <div class="item-info">
                <h4 @click="viewDetail(item)" style="cursor: pointer;">{{ item.itemName }}</h4>
                <p class="item-price">¥{{ item.price }}</p>
                <p class="item-description">{{ item.description }}</p>
                <div v-if="isMyItem(item)" class="item-footer" @click.stop>
                  <div class="item-actions">
                    <el-button size="small" @click="handleEdit(item)">编辑</el-button>
                    <el-button size="small" type="danger" @click="handleDelete(item)">删除</el-button>
                    <el-button v-if="item.status === 1" size="small" @click="handleOffline(item)">下架</el-button>
                    <el-button v-else-if="item.status === 2" size="small" @click="handleOnline(item)">上架</el-button>
                  </div>
                </div>
              </div>
            </el-card>
          </el-col>
        </el-row>
        <el-empty v-else-if="!loading" description="暂无物品数据" />
      </div>
      <el-pagination
        v-model:current-page="current"
        v-model:page-size="size"
        :total="total"
        @current-change="loadItems"
        style="margin-top: 20px; justify-content: center"
      />

      <!-- 编辑对话框 -->
      <el-dialog v-model="showEditDialog" :title="editingItem ? '编辑物品' : '发布物品'" width="700px">
        <el-form :model="form" label-width="100px">
          <el-form-item label="物品名称" required>
            <el-input v-model="form.itemName" />
          </el-form-item>
          <el-form-item label="价格" required>
            <el-input-number v-model="form.price" :min="0" :precision="2" style="width: 100%" />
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
          <el-button @click="showEditDialog = false">取消</el-button>
          <el-button type="primary" @click="handleUpdate" :loading="publishLoading">保存</el-button>
        </template>
      </el-dialog>

      <!-- 发布对话框 -->
      <el-dialog v-model="showPublishDialog" title="发布物品" width="700px">
        <el-form :model="form" label-width="100px">
          <el-form-item label="物品名称" required>
            <el-input v-model="form.itemName" />
          </el-form-item>
          <el-form-item label="价格" required>
            <el-input-number v-model="form.price" :min="0" :precision="2" style="width: 100%" />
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
import { ref, reactive, onMounted, watch, computed } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { useUserStore } from '@/store/user'
import { fleaMarketApi } from '@/api'
import { ElMessage, ElMessageBox } from 'element-plus'
import ImageUpload from '@/components/ImageUpload.vue'

const route = useRoute()
const router = useRouter()

const userStore = useUserStore()
const items = ref([])
const keyword = ref('')
const current = ref(1)
const size = ref(12)
const total = ref(0)
const showPublishDialog = ref(false)
const showEditDialog = ref(false)
const editingItem = ref(null)
const loading = ref(false)
const publishLoading = ref(false)

const form = reactive({
  itemName: '',
  price: 0,
  description: '',
  contact: '',
  images: []
})

const getFirstImage = (images) => {
  if (!images) return null
  try {
    const imgList = JSON.parse(images)
    return imgList[0] || null
  } catch {
    return null
  }
}

const loadItems = async () => {
  loading.value = true
  try {
    const res = await fleaMarketApi.page({
      current: current.value,
      size: size.value,
      keyword: keyword.value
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

const isMyItem = (item) => {
  if (!userStore.isLogin || !userStore.userInfo) return false
  return item.userId === userStore.userInfo.id
}

const handlePublish = async () => {
  if (!form.itemName || !form.price) {
    ElMessage.warning('请填写必填项')
    return
  }
  publishLoading.value = true
  try {
    await fleaMarketApi.publish({
      ...form,
      images: form.images && form.images.length > 0 ? JSON.stringify(form.images) : null
    })
    ElMessage.success('发布成功')
    showPublishDialog.value = false
    Object.assign(form, { itemName: '', price: 0, description: '', contact: '', images: [] })
    loadItems()
  } catch (error) {
    ElMessage.error('发布失败')
  } finally {
    publishLoading.value = false
  }
}

const handleEdit = (item) => {
  editingItem.value = item
  Object.assign(form, {
    itemName: item.itemName,
    price: item.price,
    description: item.description,
    contact: item.contact,
    images: item.images ? (typeof item.images === 'string' ? JSON.parse(item.images) : item.images) : []
  })
  showEditDialog.value = true
}

const handleUpdate = async () => {
  if (!form.itemName || !form.price) {
    ElMessage.warning('请填写必填项')
    return
  }
  publishLoading.value = true
  try {
    await fleaMarketApi.update({
      id: editingItem.value.id,
      ...form,
      images: form.images && form.images.length > 0 ? JSON.stringify(form.images) : null
    })
    ElMessage.success('更新成功')
    showEditDialog.value = false
    editingItem.value = null
    Object.assign(form, { itemName: '', price: 0, description: '', contact: '', images: [] })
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
    await fleaMarketApi.delete(item.id)
    ElMessage.success('删除成功')
    loadItems()
  } catch (error) {
    if (error !== 'cancel') {
      ElMessage.error('删除失败')
    }
  }
}

const handleOffline = async (item) => {
  try {
    await fleaMarketApi.offline(item.id)
    ElMessage.success('下架成功')
    loadItems()
  } catch (error) {
    ElMessage.error('操作失败')
  }
}

const handleOnline = async (item) => {
  try {
    await fleaMarketApi.online(item.id)
    ElMessage.success('上架成功')
    loadItems()
  } catch (error) {
    ElMessage.error('操作失败')
  }
}

const viewDetail = (item) => {
  router.push(`/flea-market/${item.id}`)
}

onMounted(() => {
  loadItems()
})

// 监听路由变化，确保切换页面时重新加载数据
watch(() => route.path, (newPath) => {
  if (newPath === '/flea-market') {
    current.value = 1
    keyword.value = ''
    loadItems()
  }
})
</script>

<style scoped>
.flea-market-page {
  padding: 20px 0;
  width: 100%;
  box-sizing: border-box;
}

.action-bar {
  display: flex;
  justify-content: space-between;
  margin-bottom: 20px;
  flex-wrap: wrap;
  gap: 10px;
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

.item-price {
  color: #f56c6c;
  font-size: 18px;
  font-weight: bold;
  margin-bottom: 8px;
}

.item-description {
  color: #909399;
  font-size: 12px;
  overflow: hidden;
  text-overflow: ellipsis;
  display: -webkit-box;
  -webkit-line-clamp: 2;
  -webkit-box-orient: vertical;
  flex: 1;
  margin-bottom: 10px;
}

.item-footer {
  margin-top: auto;
  padding-top: 10px;
  border-top: 1px solid #f0f0f0;
}

.item-actions {
  display: flex;
  gap: 5px;
  flex-wrap: wrap;
}

@media (max-width: 1200px) {
  .flea-market-page :deep(.el-col) {
    width: 25% !important;
  }
}

@media (max-width: 992px) {
  .flea-market-page :deep(.el-col) {
    width: 33.333% !important;
  }
}

@media (max-width: 768px) {
  .flea-market-page {
    padding: 10px;
  }
  
  .flea-market-page :deep(.el-col) {
    width: 50% !important;
  }
  
  .action-bar {
    flex-direction: column;
  }
  
  .action-bar .el-input {
    width: 100% !important;
  }
}

@media (max-width: 576px) {
  .flea-market-page :deep(.el-col) {
    width: 100% !important;
  }
}
</style>
