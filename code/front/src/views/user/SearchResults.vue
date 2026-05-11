<template>
  <div class="search-results-container">
    <!-- 搜索框和筛选 -->
    <el-card class="search-header">
      <div class="search-input-wrapper">
        <el-input
          v-model="keyword"
          placeholder="搜索帖子、失物、商品、跑腿、组局、学习服务..."
          clearable
          @keyup.enter="handleSearch"
        >
          <template #prefix>
            <el-icon><Search /></el-icon>
          </template>
          <template #append>
            <el-button type="primary" @click="handleSearch">搜索</el-button>
          </template>
        </el-input>
      </div>
      
      <!-- 类型筛选 -->
      <div class="type-filters">
        <el-radio-group v-model="selectedTypes" @change="handleTypeChange">
          <el-radio-button label="">全部</el-radio-button>
          <el-radio-button label="post">帖子</el-radio-button>
          <el-radio-button label="lost_found">失物招领</el-radio-button>
          <el-radio-button label="flea_market">跳蚤市场</el-radio-button>
          <el-radio-button label="errand">跑腿</el-radio-button>
          <el-radio-button label="group_activity">组局</el-radio-button>
          <el-radio-button label="study_service">学习服务</el-radio-button>
        </el-radio-group>
      </div>
      
      <!-- 搜索历史 -->
      <div v-if="searchHistory.length > 0" class="search-history">
        <span class="history-label">搜索历史：</span>
        <el-tag
          v-for="(item, index) in searchHistory"
          :key="index"
          class="history-tag"
          closable
          @close="removeHistory(index)"
          @click="searchFromHistory(item)"
        >
          {{ item }}
        </el-tag>
      </div>
    </el-card>

    <!-- 搜索结果 -->
    <div v-if="keyword" class="results-section">
      <div class="results-header">
        <span class="results-count">找到 {{ total }} 条结果</span>
        <el-select v-model="sortBy" style="width: 150px" @change="handleSearch">
          <el-option label="按时间排序" value="time" />
          <el-option label="按相关性排序" value="relevance" />
        </el-select>
      </div>

      <el-empty v-if="!loading && results.length === 0" description="没有找到相关结果" />
      
      <div v-loading="loading" class="results-list">
        <el-card
          v-for="item in results"
          :key="`${item.type}-${item.id}`"
          class="result-item"
          shadow="hover"
          @click="handleItemClick(item)"
        >
          <div class="result-header">
            <el-tag :type="getTypeTagType(item.type)" size="small">
              {{ item.typeName }}
            </el-tag>
            <span class="result-time">{{ formatDateTime(item.createTime) }}</span>
          </div>
          
          <h3 class="result-title" v-html="highlightKeyword(item.title)"></h3>
          
          <div class="result-summary" v-html="highlightKeyword(item.summary || item.content)"></div>
          
          <!-- 额外信息 -->
          <div v-if="item.extraInfo" class="result-extra">
            <span v-if="getExtraInfo(item, 'price')" class="extra-item">
              <el-icon><Money /></el-icon>
              ¥{{ getExtraInfo(item, 'price') }}
            </span>
            <span v-if="getExtraInfo(item, 'location')" class="extra-item">
              <el-icon><Location /></el-icon>
              {{ getExtraInfo(item, 'location') }}
            </span>
            <span v-if="item.viewCount !== null && item.viewCount !== undefined" class="extra-item">
              <el-icon><View /></el-icon>
              {{ item.viewCount }} 浏览
            </span>
            <span v-if="item.likeCount !== null && item.likeCount !== undefined" class="extra-item">
              <el-icon><Star /></el-icon>
              {{ item.likeCount }} 点赞
            </span>
          </div>
          
          <!-- 图片预览 -->
          <div v-if="item.images" class="result-images">
            <el-image
              v-for="(img, idx) in parseImages(item.images)"
              :key="idx"
              :src="img"
              :preview-src-list="parseImages(item.images)"
              :initial-index="idx"
              fit="cover"
              class="result-image"
            />
          </div>
        </el-card>
      </div>

      <!-- 分页 -->
      <el-pagination
        v-if="total > 0"
        v-model:current-page="currentPage"
        v-model:page-size="pageSize"
        :total="total"
        :page-sizes="[10, 20, 50]"
        layout="total, sizes, prev, pager, next, jumper"
        @size-change="handleSizeChange"
        @current-change="handlePageChange"
      />
    </div>

    <!-- 空状态 -->
    <el-empty v-else description="请输入关键词进行搜索" />
  </div>
</template>

<script setup>
import { ref, onMounted, watch } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { searchApi } from '@/api'
import { formatDateTime } from '@/utils/formatTime'
import { Search, Money, Location, View, Star } from '@element-plus/icons-vue'
import { ElMessage } from 'element-plus'

const route = useRoute()
const router = useRouter()

const keyword = ref('')
const selectedTypes = ref('')
const results = ref([])
const loading = ref(false)
const total = ref(0)
const currentPage = ref(1)
const pageSize = ref(10)
const sortBy = ref('time')
const searchHistory = ref([])

// 从路由参数获取关键词
onMounted(() => {
  if (route.query.keyword) {
    keyword.value = route.query.keyword
    handleSearch()
  }
  loadSearchHistory()
})

// 监听路由变化
watch(() => route.query.keyword, (newKeyword) => {
  if (newKeyword && newKeyword !== keyword.value) {
    keyword.value = newKeyword
    handleSearch()
  }
})

// 搜索
const handleSearch = () => {
  if (!keyword.value || !keyword.value.trim()) {
    ElMessage.warning('请输入搜索关键词')
    return
  }
  
  const searchKeyword = keyword.value.trim()
  saveSearchHistory(searchKeyword)
  
  loading.value = true
  currentPage.value = 1
  
  const params = {
    keyword: searchKeyword,
    current: currentPage.value,
    size: pageSize.value
  }
  
  if (selectedTypes.value) {
    params.types = selectedTypes.value
  }
  
  searchApi.globalSearch(params)
    .then(res => {
      if (res.data) {
        results.value = res.data.records || []
        total.value = res.data.total || 0
      }
    })
    .catch(error => {
      console.error('搜索失败', error)
      ElMessage.error('搜索失败，请稍后重试')
    })
    .finally(() => {
      loading.value = false
    })
}

// 类型筛选变化
const handleTypeChange = () => {
  if (keyword.value) {
    handleSearch()
  }
}

// 分页变化
const handlePageChange = (page) => {
  currentPage.value = page
  if (keyword.value) {
    const params = {
      keyword: keyword.value.trim(),
      current: page,
      size: pageSize.value
    }
    if (selectedTypes.value) {
      params.types = selectedTypes.value
    }
    
    loading.value = true
    searchApi.globalSearch(params)
      .then(res => {
        if (res.data) {
          results.value = res.data.records || []
          total.value = res.data.total || 0
        }
        window.scrollTo(0, 0)
      })
      .catch(error => {
        console.error('搜索失败', error)
        ElMessage.error('搜索失败，请稍后重试')
      })
      .finally(() => {
        loading.value = false
      })
  }
}

const handleSizeChange = (size) => {
  pageSize.value = size
  handlePageChange(1)
}

// 点击结果项
const handleItemClick = (item) => {
  let path = ''
  switch (item.type) {
    case 'post':
      path = `/post/${item.id}`
      break
    case 'lost_found':
      path = `/lost-found?detail=${item.id}`
      break
    case 'flea_market':
      path = `/flea-market/${item.id}`
      break
    case 'errand':
      path = `/errand?detail=${item.id}`
      break
    case 'group_activity':
      path = `/group-activity?detail=${item.id}`
      break
    case 'study_service':
      path = `/study-service/${item.id}`
      break
  }
  if (path) {
    router.push(path)
  }
}

// 高亮关键词
const highlightKeyword = (text) => {
  if (!text || !keyword.value) return text
  const keywordStr = keyword.value.trim()
  const regex = new RegExp(`(${keywordStr})`, 'gi')
  return text.replace(regex, '<mark>$1</mark>')
}

// 获取类型标签样式
const getTypeTagType = (type) => {
  const typeMap = {
    post: 'primary',
    lost_found: 'success',
    flea_market: 'warning',
    errand: 'info',
    group_activity: 'danger',
    study_service: ''
  }
  return typeMap[type] || ''
}

// 解析图片
const parseImages = (imagesJson) => {
  if (!imagesJson) return []
  try {
    const images = JSON.parse(imagesJson)
    return Array.isArray(images) ? images : []
  } catch {
    return []
  }
}

// 获取额外信息
const getExtraInfo = (item, key) => {
  if (!item.extraInfo) return null
  try {
    const extra = JSON.parse(item.extraInfo)
    return extra[key]
  } catch {
    return null
  }
}

// 搜索历史
const loadSearchHistory = () => {
  const history = localStorage.getItem('searchHistory')
  if (history) {
    try {
      searchHistory.value = JSON.parse(history)
    } catch {
      searchHistory.value = []
    }
  }
}

const saveSearchHistory = (keyword) => {
  if (!keyword || keyword.trim().length === 0) return
  
  const keywordStr = keyword.trim()
  // 移除重复项
  searchHistory.value = searchHistory.value.filter(item => item !== keywordStr)
  // 添加到开头
  searchHistory.value.unshift(keywordStr)
  // 限制最多10条
  if (searchHistory.value.length > 10) {
    searchHistory.value = searchHistory.value.slice(0, 10)
  }
  // 保存到localStorage
  localStorage.setItem('searchHistory', JSON.stringify(searchHistory.value))
}

const removeHistory = (index) => {
  searchHistory.value.splice(index, 1)
  localStorage.setItem('searchHistory', JSON.stringify(searchHistory.value))
}

const searchFromHistory = (keyword) => {
  keyword.value = keyword
  handleSearch()
}
</script>

<style scoped>
.search-results-container {
  max-width: 1200px;
  margin: 0 auto;
}

.search-header {
  margin-bottom: 20px;
}

.search-input-wrapper {
  margin-bottom: 20px;
}

.type-filters {
  margin-bottom: 15px;
}

.search-history {
  margin-top: 15px;
  padding-top: 15px;
  border-top: 1px solid #ebeef5;
}

.history-label {
  font-size: 14px;
  color: #909399;
  margin-right: 10px;
}

.history-tag {
  margin-right: 8px;
  margin-bottom: 8px;
  cursor: pointer;
}

.results-section {
  margin-top: 20px;
}

.results-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 20px;
}

.results-count {
  font-size: 16px;
  color: #606266;
}

.results-list {
  margin-bottom: 20px;
}

.result-item {
  margin-bottom: 20px;
  cursor: pointer;
  transition: all 0.3s;
}

.result-item:hover {
  transform: translateY(-2px);
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.1);
}

.result-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 10px;
}

.result-time {
  font-size: 12px;
  color: #909399;
}

.result-title {
  font-size: 18px;
  font-weight: 600;
  color: #303133;
  margin: 10px 0;
  line-height: 1.5;
}

.result-title :deep(mark) {
  background-color: #fff566;
  padding: 0 2px;
  border-radius: 2px;
}

.result-summary {
  color: #606266;
  line-height: 1.6;
  margin-bottom: 10px;
  display: -webkit-box;
  -webkit-line-clamp: 2;
  -webkit-box-orient: vertical;
  overflow: hidden;
}

.result-summary :deep(mark) {
  background-color: #fff566;
  padding: 0 2px;
  border-radius: 2px;
}

.result-extra {
  display: flex;
  flex-wrap: wrap;
  gap: 15px;
  margin-top: 10px;
  font-size: 14px;
  color: #909399;
}

.extra-item {
  display: flex;
  align-items: center;
  gap: 4px;
}

.result-images {
  display: flex;
  gap: 10px;
  margin-top: 15px;
  flex-wrap: wrap;
}

.result-image {
  width: 100px;
  height: 100px;
  border-radius: 4px;
  cursor: pointer;
}

.result-image :deep(.el-image__inner) {
  object-position: center;
}

:deep(.el-pagination) {
  justify-content: center;
  margin-top: 30px;
}
</style>
