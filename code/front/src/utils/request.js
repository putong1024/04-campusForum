import axios from 'axios'
import { ElMessage } from 'element-plus'
import router from '@/router'

const request = axios.create({
  baseURL: '/api',
  timeout: 10000
})

// 请求拦截器
request.interceptors.request.use(
  config => {
    // 登录接口不需要token，直接返回
    const url = config.url || ''
    if (url.includes('/admin/login') || url.includes('/user/login') || url.includes('/user/register')) {
      return config
    }
    // 优先使用管理员token，如果没有则使用用户token
    const adminToken = localStorage.getItem('adminToken')
    const userToken = localStorage.getItem('token')
    const token = adminToken || userToken
    if (token) {
      config.headers.Authorization = `Bearer ${token}`
    }
    return config
  },
  error => {
    return Promise.reject(error)
  }
)

// 响应拦截器
request.interceptors.response.use(
  response => {
    const res = response.data
    if (res.code === 200) {
      return res
    } else {
      ElMessage.error(res.message || '请求失败')
      return Promise.reject(new Error(res.message || '请求失败'))
    }
  },
  error => {
    // 检查是否在登录页面或注册页面
    const currentPath = router.currentRoute.value.path
    const isLoginPage = currentPath === '/login' || currentPath === '/admin/login' || currentPath.startsWith('/register')
    
    if (error.response) {
      if (error.response.status === 401) {
        // 检查是否在登录页面，避免循环跳转
        if (!isLoginPage) {
          ElMessage.error('未登录或登录已过期')
          // 清除所有token
          localStorage.removeItem('token')
          localStorage.removeItem('userInfo')
          localStorage.removeItem('adminToken')
          localStorage.removeItem('adminInfo')
          // 根据当前路径判断跳转
          if (currentPath.startsWith('/admin')) {
            router.push('/admin/login')
          } else {
            router.push('/login')
          }
        }
      } else {
        // 非401错误，在登录页不显示错误信息，避免干扰用户
        if (!isLoginPage) {
          const errorMessage = error.response.data?.message || error.response.data?.error || '请求失败'
          if (errorMessage !== '未登录或登录已过期') {
            ElMessage.error(errorMessage)
          }
        }
      }
    } else {
      // 网络错误，在登录页不显示错误信息
      if (!isLoginPage) {
        ElMessage.error('网络错误')
      }
    }
    return Promise.reject(error)
  }
)

export default request
