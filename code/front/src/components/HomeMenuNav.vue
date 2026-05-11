<template>
  <div class="home-menu-nav">
    <!-- 顶部图标菜单 -->
    <div class="icon-menu-row">
      <div
        v-for="item in iconMenuItems"
        :key="item.key"
        class="icon-menu-item"
        @click="handleIconMenuClick(item)"
      >
        <div class="icon-wrapper" :style="{ backgroundColor: item.bgColor || '#ffffff' }">
          <div class="icon-container">
            <el-icon :size="30" :color="item.iconColor">
              <component :is="item.icon" />
            </el-icon>
          </div>
        </div>
        <span class="icon-label">{{ item.label }}</span>
      </div>
    </div>

    <!-- 底部文本标签菜单 -->
<!--    <div class="text-menu-row">-->
<!--      <div-->
<!--        v-for="item in textMenuItems"-->
<!--        :key="item.key"-->
<!--        class="text-menu-item"-->
<!--        :class="{ active: activeTextMenu === item.key }"-->
<!--        @click="handleTextMenuClick(item)"-->
<!--      >-->
<!--        {{ item.label }}-->
<!--      </div>-->
<!--    </div>-->
  </div>
</template>

<script setup>
import { computed } from 'vue'
import { useRouter, useRoute } from 'vue-router'
import {
  ChatLineRound,
  Van,
  ShoppingBag,
  Bell,
  Document,
  Box,
  User,
  Link
} from '@element-plus/icons-vue'

const router = useRouter()
const route = useRoute()

// 根据当前路由自动设置激活状态
const activeTextMenu = computed(() => {
  const path = route.path
  if (path === '/home' || path === '/') {
    return 'home'
  } else if (path.startsWith('/errand')) {
    return 'errand'
  } else if (path.startsWith('/flea-market')) {
    return 'flea-market'
  } else if (path.startsWith('/group-activity')) {
    return 'group-activity'
  } else if (path.startsWith('/study-service')) {
    return 'study-service'
  } else if (path.startsWith('/lost-found')) {
    return 'lost-found'
  } else if (path.startsWith('/campus-notice')) {
    return 'campus-notice'
  } else if (path === '/section/1') {
    return 'confession'
  }
  return ''
})

const iconMenuItems = [
  {
    key: 'flea-market',
    label: '跳蚤市场',
    icon: ShoppingBag,
    iconColor: '#E6A23C',
    route: '/flea-market',
    bgColor: '#FFF8E1'
  },
  {
    key: 'errand',
    label: '跑腿服务',
    icon: Van,
    iconColor: '#409EFF',
    route: '/errand',
    bgColor: '#E3F2FD'
  },
  {
    key: 'study-service',
    label: '学习服务',
    icon: Document,
    iconColor: '#67C23A',
    route: '/study-service',
    bgColor: '#F0F9FF'
  },
  {
    key: 'lost-found',
    label: '失物招领',
    icon: Box,
    iconColor: '#F56C6C',
    route: '/lost-found',
    bgColor: '#FFF0F0'
  },
  {
    key: 'campus-notice',
    label: '校园公告',
    icon: Bell,
    iconColor: '#909399',
    route: '/campus-notice',
    bgColor: '#F5F7FA'
  },
  {
    key: 'message',
    label: '消息中心',
    icon: ChatLineRound,
    iconColor: '#67C23A',
    route: '/message-center',
    bgColor: '#F0F9FF'
  },
  {
    key: 'group-activity',
    label: '组局',
    icon: Link,
    iconColor: '#9C27B0',
    route: '/group-activity',
    bgColor: '#F3E5F5'
  },
  {
    key: 'profile',
    label: '个人中心',
    icon: User,
    iconColor: '#409EFF',
    route: '/profile',
    bgColor: '#E3F2FD'
  }
]

const textMenuItems = [
  {
    key: 'confession',
    label: '表白墙',
    route: '/section/1'
  },
  {
    key: 'campus-notice',
    label: '校园公告',
    route: '/campus-notice'
  }
]

const handleIconMenuClick = (item) => {
  if (item.route) {
    router.push(item.route)
  }
}

const handleTextMenuClick = (item) => {
  if (item.route) {
    router.push(item.route)
  }
}
</script>

<style scoped>
.home-menu-nav {
  background: linear-gradient(135deg, #f5f7fa 0%, #ffffff 100%);
  padding: 24px;
  margin-bottom: 24px;
  border-radius: 16px;
  box-shadow: 0 2px 12px rgba(0, 0, 0, 0.04);
}

.icon-menu-row {
  display: grid;
  grid-template-columns: repeat(auto-fit, minmax(90px, 1fr));
  gap: 20px;
  margin-bottom: 24px;
  justify-items: center;
}

.icon-menu-item {
  display: flex;
  flex-direction: column;
  align-items: center;
  cursor: pointer;
  flex: 0 0 auto;
  min-width: 90px;
  transition: all 0.3s cubic-bezier(0.4, 0, 0.2, 1);
}

.icon-menu-item:hover {
  transform: translateY(-4px);
}

.icon-menu-item:hover .icon-label {
  color: #409EFF;
}

.icon-wrapper {
  width: 64px;
  height: 64px;
  background: #ffffff;
  border-radius: 16px;
  display: flex;
  align-items: center;
  justify-content: center;
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.08);
  margin-bottom: 10px;
  transition: all 0.3s cubic-bezier(0.4, 0, 0.2, 1);
  position: relative;
  overflow: hidden;
}

.icon-wrapper::before {
  content: '';
  position: absolute;
  top: 0;
  left: 0;
  right: 0;
  bottom: 0;
  background: linear-gradient(135deg, rgba(255, 255, 255, 0.1) 0%, rgba(255, 255, 255, 0) 100%);
  opacity: 0;
  transition: opacity 0.3s;
}

.icon-menu-item:hover .icon-wrapper::before {
  opacity: 1;
}

.icon-container {
  position: relative;
  display: flex;
  align-items: center;
  justify-content: center;
  width: 100%;
  height: 100%;
  z-index: 1;
}

.icon-menu-item:hover .icon-wrapper {
  box-shadow: 0 8px 20px rgba(0, 0, 0, 0.12);
  transform: scale(1.05);
}

.icon-label {
  font-size: 13px;
  color: #606266;
  text-align: center;
  white-space: nowrap;
  font-weight: 500;
  transition: color 0.3s;
}

.text-menu-row {
  display: flex;
  justify-content: center;
  align-items: center;
  gap: 40px;
  flex-wrap: wrap;
  padding-top: 16px;
  border-top: 1px solid rgba(228, 231, 237, 0.6);
  min-height: 50px;
}

.text-menu-item {
  font-size: 15px;
  color: #909399;
  cursor: pointer;
  padding: 10px 0;
  position: relative;
  transition: all 0.3s;
  font-weight: 500;
  letter-spacing: 0.5px;
}

.text-menu-item::before {
  content: '';
  position: absolute;
  bottom: 0;
  left: 50%;
  transform: translateX(-50%);
  width: 0;
  height: 3px;
  background: linear-gradient(90deg, #409EFF 0%, #67C23A 100%);
  border-radius: 2px;
  transition: width 0.3s;
}

.text-menu-item:hover {
  color: #409EFF;
}

.text-menu-item:hover::before {
  width: 80%;
}

.text-menu-item.active {
  color: #409EFF;
  font-weight: 600;
}

.text-menu-item.active::before {
  width: 100%;
  background: linear-gradient(90deg, #409EFF 0%, #67C23A 100%);
}

@media (max-width: 992px) {
  .icon-menu-row {
    grid-template-columns: repeat(auto-fit, minmax(80px, 1fr));
    gap: 16px;
  }
  
  .text-menu-row {
    gap: 24px;
  }
}

@media (max-width: 768px) {
  .home-menu-nav {
    padding: 20px 16px;
    border-radius: 12px;
  }

  .icon-menu-row {
    gap: 12px;
    margin-bottom: 20px;
  }

  .icon-menu-item {
    min-width: 75px;
  }

  .icon-wrapper {
    width: 56px;
    height: 56px;
    border-radius: 14px;
  }

  .icon-label {
    font-size: 12px;
  }

  .text-menu-row {
    gap: 20px;
    overflow-x: auto;
    justify-content: flex-start;
    padding-top: 14px;
    -webkit-overflow-scrolling: touch;
    scrollbar-width: none;
  }

  .text-menu-row::-webkit-scrollbar {
    display: none;
  }

  .text-menu-item {
    font-size: 14px;
    white-space: nowrap;
    padding: 8px 0;
  }
}

@media (max-width: 576px) {
  .home-menu-nav {
    padding: 16px 12px;
  }

  .icon-menu-row {
    gap: 10px;
  }

  .icon-menu-item {
    min-width: 65px;
  }

  .icon-wrapper {
    width: 50px;
    height: 50px;
    border-radius: 12px;
  }

  .icon-label {
    font-size: 11px;
  }

  .text-menu-row {
    gap: 16px;
  }

  .text-menu-item {
    font-size: 13px;
  }
}
</style>