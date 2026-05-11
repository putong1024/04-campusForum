<template>
  <div class="home-container">
    <!-- 菜单导航 -->
    <HomeMenuNav />
    
    <el-row :gutter="20">
      <el-col :span="18">
        <el-tabs v-model="activeTab" @tab-change="handleTabChange">
          <el-tab-pane label="推荐" name="recommend">
            <post-list :posts="posts" :loading="loading" :show-divider="true" />
          </el-tab-pane>
          <el-tab-pane label="最新" name="latest">
            <post-list :posts="posts" :loading="loading" :show-divider="true" />
          </el-tab-pane>
          <el-tab-pane label="热门" name="hot">
            <post-list :posts="posts" :loading="loading" :show-divider="true" />
          </el-tab-pane>
        </el-tabs>
      </el-col>
      <el-col :span="6">
        <el-card>
          <template #header>
            <span>热门板块</span>
          </template>
          <div class="section-list">
            <div
              v-for="section in sections"
              :key="section.id"
              class="section-item"
              @click="$router.push(`/section/${section.id}`)"
            >
              <span>{{ section.name }}</span>
              <el-tag size="small" type="info">{{ section.postCount || 0 }}</el-tag>
            </div>
          </div>
        </el-card>
        <el-card style="margin-top: 20px">
          <template #header>
            <span>发布内容</span>
          </template>
          <el-select v-model="selectedSection" placeholder="选择板块" style="width: 100%; margin-bottom: 10px" @change="handleSectionChange">
            <el-option label="选择板块发布帖子" value="" />
            <el-option
              v-for="section in allSections"
              :key="section.id"
              :label="section.name"
              :value="section.id"
            />
          </el-select>
          <el-button type="primary" style="width: 100%" :disabled="!selectedSection" @click="handlePublish">
            发布新帖
          </el-button>
        </el-card>
      </el-col>
    </el-row>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import PostList from '@/components/PostList.vue'
import HomeMenuNav from '@/components/HomeMenuNav.vue'
import { postApi, sectionApi } from '@/api'

const router = useRouter()
const activeTab = ref('recommend')
const posts = ref([])
const sections = ref([])
const allSections = ref([])
const selectedSection = ref('')
const loading = ref(false)

// 根据标签页加载不同的数据
const loadPosts = async () => {
  loading.value = true
  try {
    const params = {
      current: 1,
      size: 20,
      sortType: activeTab.value // recommend, latest, hot
    }
    const res = await postApi.page(params)
    posts.value = res.data.records || []
  } catch (error) {
    console.error('加载帖子失败', error)
    posts.value = []
  } finally {
    loading.value = false
  }
}

const loadSections = async () => {
  try {
    const res = await sectionApi.getEnabled()
    if (res && res.data && Array.isArray(res.data)) {
      // 确保postCount字段存在，支持postCount和post_count两种命名方式
      allSections.value = res.data.map(section => {
        // 支持两种字段名：postCount（驼峰）和post_count（下划线）
        const count = section.postCount !== undefined ? section.postCount : 
                     (section.post_count !== undefined ? section.post_count : 0)
        // 确保是数字类型
        const postCount = typeof count === 'number' ? count : (parseInt(count) || 0)
        return {
          ...section,
          postCount: postCount
        }
      })
      // 按postCount排序，取前5个热门板块
      sections.value = [...allSections.value]
        .sort((a, b) => (b.postCount || 0) - (a.postCount || 0))
        .slice(0, 5)
    } else {
      console.warn('获取板块数据格式异常:', res)
      allSections.value = []
      sections.value = []
    }
  } catch (error) {
    console.error('加载板块失败', error)
    allSections.value = []
    sections.value = []
  }
}

const handleSectionChange = () => {
  // 板块变化时，可以做一些处理
}

const handlePublish = () => {
  if (!selectedSection.value) return
  const section = allSections.value.find(s => s.id === selectedSection.value)
  if (!section) return
  
  // 根据板块名称跳转到不同的发布页面
  const sectionName = section.name
  if (sectionName === '跳蚤市场') {
    router.push('/flea-market')
  } else if (sectionName === '跑腿') {
    router.push('/errand')
  } else if (sectionName === '组局') {
    router.push('/group-activity')
  } else if (sectionName === '学习服务') {
    router.push('/study-service')
  } else if (sectionName === '失物招领') {
    router.push('/lost-found')
  } else {
    // 普通板块，跳转到发布帖子页面
    router.push(`/publish?sectionId=${selectedSection.value}`)
  }
}

const handleTabChange = (tabName) => {
  activeTab.value = tabName
  loadPosts()
}

onMounted(() => {
  loadPosts()
  loadSections()
})
</script>

<style scoped>
.home-container {
  padding: 20px 0;
  width: 100%;
  box-sizing: border-box;
}

.section-list {
  display: flex;
  flex-direction: column;
  gap: 10px;
}

.section-item {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 10px;
  cursor: pointer;
  border-radius: 4px;
  transition: background 0.3s;
}

.section-item:hover {
  background: #f5f7fa;
}

@media (max-width: 992px) {
  .home-container :deep(.el-col) {
    width: 100% !important;
  }
  
  .home-container :deep(.el-col:first-child) {
    margin-bottom: 20px;
  }
}

@media (max-width: 768px) {
  .home-container {
    padding: 10px;
  }
}
</style>
