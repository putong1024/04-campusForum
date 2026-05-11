<template>
  <el-container>
    <el-header>
      <div class="header-content">
        <div class="logo" @click="$router.push('/home')">
          <h2>校园论坛</h2>
        </div>
        <el-menu
          mode="horizontal"
          :default-active="activeMenu"
          class="header-menu"
          @select="handleMenuSelect"
        >
          <el-menu-item index="/home">首页</el-menu-item>
          <el-menu-item v-for="section in sections" :key="section.id" :index="`/section/${section.id}`">
            {{ section.name }}
          </el-menu-item>
          <el-menu-item index="/campus-notice">校园公告</el-menu-item>
          <el-menu-item index="/lost-found">失物招领</el-menu-item>
          <el-menu-item index="/flea-market">跳蚤市场</el-menu-item>
          <el-menu-item index="/errand">跑腿</el-menu-item>
          <el-menu-item index="/group-activity">组局</el-menu-item>
          <el-menu-item index="/study-service">学习服务</el-menu-item>
        </el-menu>
        <div class="search-box">
          <el-autocomplete
            v-model="searchKeyword"
            :fetch-suggestions="handleSearchSuggestions"
            placeholder="搜索帖子、失物、商品、跑腿、组局、学习服务..."
            class="search-input"
            clearable
            @select="handleSearchSelect"
            @keyup.enter="handleSearch"
          >
            <template #default="{ item }">
              <div class="suggestion-item">
                <span class="suggestion-type">{{ item.typeName }}</span>
                <span class="suggestion-title">{{ item.title }}</span>
              </div>
            </template>
            <template #suffix>
              <el-icon class="search-icon" @click="handleSearch">
                <Search />
              </el-icon>
            </template>
          </el-autocomplete>
        </div>
        <div class="user-info">
          <el-button v-if="!userStore.isLogin" @click="$router.push('/login')">登录</el-button>
          <el-dropdown v-else>
            <span class="user-dropdown">
              <el-avatar :src="userStore.userInfo?.avatar" :size="30" />
              <span style="margin-left: 8px">{{ userStore.userInfo?.nickname }}</span>
            </span>
            <template #dropdown>
              <el-dropdown-menu>
                <el-dropdown-item @click="$router.push('/profile')">个人中心</el-dropdown-item>
                <el-dropdown-item @click="$router.push('/message-center')">
                  消息中心
                  <el-badge v-if="unreadCount > 0" :value="unreadCount" class="badge" />
                </el-dropdown-item>
                <el-dropdown-item @click="handleLogout">退出登录</el-dropdown-item>
              </el-dropdown-menu>
            </template>
          </el-dropdown>
        </div>
      </div>
    </el-header>
    <el-main>
      <router-view :key="route.path" />
    </el-main>
  </el-container>
</template>

<script setup>
import { ref, computed, onMounted, onUnmounted } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { useUserStore } from '@/store/user'
import { sectionApi, messageApi, chatApi, searchApi } from '@/api'
import { ElMessage } from 'element-plus'
import { Search } from '@element-plus/icons-vue'

const route = useRoute()
const router = useRouter()
const userStore = useUserStore()
const sections = ref([])
const unreadCount = ref(0)
const searchKeyword = ref('')
let unreadTimer = null

const activeMenu = computed(() => {
  // 确保路径匹配，包括子路由
  const path = route.path
  // 如果是子路由，需要匹配父路径
  if (path.startsWith('/section/')) {
    return path
  }
  return path
})

const loadUnreadCount = async () => {
  if (userStore.isLogin) {
    try {
      const res = await messageApi.getUnreadCount()
      let total = res.data || 0
      
      // 加载私聊未读数
      try {
        const chatRes = await chatApi.getUnreadCount()
        total += (chatRes.data || 0)
      } catch (error) {
        console.error('获取私聊未读数失败', error)
      }
      
      unreadCount.value = total
    } catch (error) {
      console.error('获取未读消息数失败', error)
    }
  }
}

onMounted(async () => {
  try {
    const res = await sectionApi.getEnabled()
    // 过滤掉已经在固定菜单中的板块（跳蚤市场、跑腿、组局、学习服务、失物招领、校园公告）
    const fixedMenuNames = ['跳蚤市场', '跑腿', '组局', '学习服务', '失物招领', '校园公告']
    sections.value = res.data.filter(section => !fixedMenuNames.includes(section.name))
  } catch (error) {
    console.error('获取板块列表失败', error)
  }
  loadUnreadCount()
  // 每30秒刷新一次未读消息数
  unreadTimer = setInterval(loadUnreadCount, 30000)
})

onUnmounted(() => {
  if (unreadTimer) {
    clearInterval(unreadTimer)
  }
})

const handleMenuSelect = (index) => {
  if (index && index !== route.path) {
    router.push(index).then(() => {
      // 路由跳转成功，强制更新
      window.scrollTo(0, 0)
    }).catch(err => {
      // 忽略重复导航错误
      if (err.name !== 'NavigationDuplicated') {
        console.error('路由跳转失败:', err)
      }
    })
  }
}

const handleLogout = () => {
  userStore.logout()
  ElMessage.success('已退出登录')
  router.push('/home')
}

// 搜索相关方法
const handleSearch = () => {
  if (!searchKeyword.value || !searchKeyword.value.trim()) {
    return
  }
  router.push({
    path: '/search',
    query: { keyword: searchKeyword.value.trim() }
  })
}

const handleSearchSelect = (item) => {
  // 点击建议项时，跳转到搜索结果页
  router.push({
    path: '/search',
    query: { keyword: item.title || searchKeyword.value }
  })
}

const handleSearchSuggestions = async (queryString, cb) => {
  if (!queryString || queryString.trim().length < 2) {
    cb([])
    return
  }
  
  try {
    const res = await searchApi.globalSearch({
      keyword: queryString.trim(),
      current: 1,
      size: 5 // 只显示前5个建议
    })
    
    if (res.data && res.data.records) {
      const suggestions = res.data.records.map(item => ({
        value: item.title,
        title: item.title,
        typeName: item.typeName,
        type: item.type,
        id: item.id
      }))
      cb(suggestions)
    } else {
      cb([])
    }
  } catch (error) {
    console.error('搜索建议获取失败', error)
    cb([])
  }
}
</script>

<style scoped>
.el-header {
  background: #fff;
  border-bottom: 1px solid #e4e7ed;
  padding: 0;
  box-shadow: 0 2px 4px rgba(0, 0, 0, 0.1);
}

.header-content {
  display: flex;
  align-items: center;
  height: 100%;
  width: 100%;
  padding: 0 20px;
}

.logo {
  cursor: pointer;
  margin-right: 40px;
  white-space: nowrap;
}

.logo h2 {
  margin: 0;
  color: #409eff;
  font-size: 20px;
}

.header-menu {
  flex: 1;
  border-bottom: none;
  overflow-x: auto;
}

.search-box {
  margin-left: 20px;
  margin-right: 20px;
  flex: 0 0 300px;
}

.search-input {
  width: 100%;
}

.search-input :deep(.el-input__inner) {
  border-radius: 20px;
}

.search-icon {
  cursor: pointer;
  color: #409eff;
}

.suggestion-item {
  display: flex;
  align-items: center;
  gap: 10px;
}

.suggestion-type {
  font-size: 12px;
  color: #909399;
  padding: 2px 8px;
  background: #f0f2f5;
  border-radius: 4px;
  white-space: nowrap;
}

.suggestion-title {
  flex: 1;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.user-info {
  margin-left: auto;
  white-space: nowrap;
}

.user-dropdown {
  display: flex;
  align-items: center;
  cursor: pointer;
}

.badge {
  margin-left: 5px;
  display: flex;
  align-items: center;
}

:deep(.el-dropdown-menu__item) {
  display: flex;
  align-items: center;
  justify-content: space-between;
}

:deep(.el-badge) {
  display: flex;
  align-items: center;
}

.el-main {
  width: 100%;
  padding: 20px;
  min-height: calc(100vh - 60px);
  box-sizing: border-box;
}

@media (max-width: 768px) {
  .header-content {
    padding: 0 10px;
  }
  
  .logo {
    margin-right: 10px;
  }
  
  .logo h2 {
    font-size: 16px;
  }
  
  .header-menu {
    flex: 0 1 auto;
    overflow-x: auto;
  }
  
  .search-box {
    display: none;
  }
  
  .el-main {
    padding: 10px;
  }
  
  .user-dropdown span:not(.badge) {
    display: none;
  }
}
</style>
