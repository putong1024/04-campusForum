import { defineStore } from 'pinia'
import { adminApi } from '@/api'

export const useAdminStore = defineStore('admin', {
  state: () => ({
    token: localStorage.getItem('adminToken') || '',
    adminInfo: JSON.parse(localStorage.getItem('adminInfo') || 'null')
  }),

  getters: {
    isLogin: (state) => !!state.token
  },

  actions: {
    setToken(token) {
      this.token = token
      localStorage.setItem('adminToken', token)
    },

    setAdminInfo(adminInfo) {
      this.adminInfo = adminInfo
      localStorage.setItem('adminInfo', JSON.stringify(adminInfo))
    },

    async login(username, password) {
      const res = await adminApi.login({ username, password })
      this.setToken(res.data)
      this.setAdminInfo({ username, type: 'admin' })
      return res
    },

    logout() {
      this.token = ''
      this.adminInfo = null
      localStorage.removeItem('adminToken')
      localStorage.removeItem('adminInfo')
    }
  }
})
