import { createRouter, createWebHistory } from 'vue-router'
import { useUserStore } from '@/store/user'
import { useAdminStore } from '@/store/admin'

const routes = [
  {
    path: '/login',
    name: 'Login',
    component: () => import('@/views/user/Login.vue'),
    meta: { title: '登录' }
  },
  {
    path: '/register',
    name: 'Register',
    component: () => import('@/views/user/Register.vue'),
    meta: { title: '注册' }
  },
  {
    path: '/',
    component: () => import('@/layouts/UserLayout.vue'),
    children: [
      {
        path: '',
        redirect: '/home'
      },
      {
        path: 'home',
        name: 'Home',
        component: () => import('@/views/user/Home.vue'),
        meta: { title: '首页' }
      },
      {
        path: 'section/:id',
        name: 'Section',
        component: () => import('@/views/user/Section.vue'),
        meta: { title: '板块' }
      },
      {
        path: 'post/:id',
        name: 'PostDetail',
        component: () => import('@/views/user/PostDetail.vue'),
        meta: { title: '帖子详情' }
      },
      {
        path: 'publish',
        name: 'Publish',
        component: () => import('@/views/user/Publish.vue'),
        meta: { title: '发布帖子', requiresAuth: true }
      },
      {
        path: 'profile',
        name: 'Profile',
        component: () => import('@/views/user/Profile.vue'),
        meta: { title: '个人中心', requiresAuth: true }
      },
      {
        path: 'lost-found',
        name: 'LostFound',
        component: () => import('@/views/user/LostFound.vue'),
        meta: { title: '失物招领', requiresAuth: true }
      },
      {
        path: 'lost-found/:id',
        name: 'LostFoundDetail',
        component: () => import('@/views/user/LostFoundDetail.vue'),
        meta: { title: '失物招领详情', requiresAuth: true }
      },
      {
        path: 'flea-market',
        name: 'FleaMarket',
        component: () => import('@/views/user/FleaMarket.vue'),
        meta: { title: '跳蚤市场' }
      },
      {
        path: 'flea-market/:id',
        name: 'FleaMarketDetail',
        component: () => import('@/views/user/FleaMarketDetail.vue'),
        meta: { title: '物品详情' }
      },
      {
        path: 'campus-notice',
        name: 'CampusNotice',
        component: () => import('@/views/user/CampusNotice.vue'),
        meta: { title: '校园公告' }
      },
      {
        path: 'errand',
        name: 'Errand',
        component: () => import('@/views/user/Errand.vue'),
        meta: { title: '跑腿', requiresAuth: true }
      },
      {
        path: 'errand/:id',
        name: 'ErrandDetail',
        component: () => import('@/views/user/ErrandDetail.vue'),
        meta: { title: '跑腿详情', requiresAuth: true }
      },
      {
        path: 'group-activity',
        name: 'GroupActivity',
        component: () => import('@/views/user/GroupActivity.vue'),
        meta: { title: '组局', requiresAuth: true }
      },
      {
        path: 'group-activity/:id',
        name: 'GroupActivityDetail',
        component: () => import('@/views/user/GroupActivityDetail.vue'),
        meta: { title: '组局详情', requiresAuth: true }
      },
      {
        path: 'study-service',
        name: 'StudyService',
        component: () => import('@/views/user/StudyService.vue'),
        meta: { title: '学习服务', requiresAuth: true }
      },
      {
        path: 'study-service/:id',
        name: 'StudyServiceDetail',
        component: () => import('@/views/user/StudyServiceDetail.vue'),
        meta: { title: '学习服务详情', requiresAuth: true }
      },
      {
        path: 'message-center',
        name: 'MessageCenter',
        component: () => import('@/views/user/MessageCenter.vue'),
        meta: { title: '消息中心', requiresAuth: true }
      },
      {
        path: 'chat',
        name: 'Chat',
        component: () => import('@/views/user/Chat.vue'),
        meta: { title: '私聊', requiresAuth: true }
      },
      {
        path: 'search',
        name: 'SearchResults',
        component: () => import('@/views/user/SearchResults.vue'),
        meta: { title: '搜索结果' }
      }
    ]
  },
  {
    path: '/admin',
    redirect: '/admin/login'
  },
  {
    path: '/admin/login',
    name: 'AdminLogin',
    component: () => import('@/views/user/Login.vue'),
    meta: { title: '管理员登录' }
  },
  {
    path: '/admin',
    component: () => import('@/layouts/AdminLayout.vue'),
    meta: { requiresAdmin: true },
    children: [
      {
        path: 'dashboard',
        name: 'AdminDashboard',
        component: () => import('@/views/admin/Dashboard.vue'),
        meta: { title: '仪表盘' }
      },
      {
        path: 'users',
        name: 'AdminUsers',
        component: () => import('@/views/admin/Users.vue'),
        meta: { title: '用户管理' }
      },
      {
        path: 'sections',
        name: 'AdminSections',
        component: () => import('@/views/admin/Sections.vue'),
        meta: { title: '板块管理' }
      },
      {
        path: 'posts',
        name: 'AdminPosts',
        component: () => import('@/views/admin/Posts.vue'),
        meta: { title: '帖子管理' }
      },
      {
        path: 'comments',
        name: 'AdminComments',
        component: () => import('@/views/admin/Comments.vue'),
        meta: { title: '评论管理' }
      },
      {
        path: 'campus-notice',
        name: 'AdminCampusNotice',
        component: () => import('@/views/admin/CampusNotice.vue'),
        meta: { title: '校园公告管理' }
      }
    ]
  }
]

const router = createRouter({
  history: createWebHistory(),
  routes
})

// 路由守卫
router.beforeEach((to, from, next) => {
  const userStore = useUserStore()
  const adminStore = useAdminStore()

  if (to.meta.requiresAuth && !userStore.isLogin) {
    next('/login')
  } else if (to.meta.requiresAdmin && !adminStore.isLogin) {
    // 管理员登录也跳转到统一登录页面
    next('/login')
  } else {
    next()
  }
})

export default router
