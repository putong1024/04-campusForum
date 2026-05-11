<template>
  <div class="login-container">
    <el-card class="login-card">
      <template #header>
        <div class="card-header">
          <h2>{{ isAdminLogin ? '管理员登录' : '用户登录' }}</h2>
        </div>
      </template>
      <el-form :model="form" :rules="rules" ref="formRef" class="login-form">
        <el-form-item prop="username">
          <el-input v-model="form.username" placeholder="请输入用户名" />
        </el-form-item>
        <el-form-item prop="password">
          <el-input v-model="form.password" type="password" placeholder="请输入密码" show-password />
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="handleLogin" :loading="loading" style="width: 100%">
            登录
          </el-button>
        </el-form-item>
        <el-form-item>
          <div class="login-links">
            <el-link v-if="!isAdminLogin" type="primary" @click="$router.push('/register')">还没有账号？立即注册</el-link>
            <el-link v-if="!isAdminLogin" type="info" @click="isAdminLogin = true" style="margin-left: 10px">管理员登录</el-link>
            <el-link v-if="isAdminLogin" type="info" @click="isAdminLogin = false">返回用户登录</el-link>
          </div>
        </el-form-item>
      </el-form>
    </el-card>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { useRouter, useRoute } from 'vue-router'
import { useUserStore } from '@/store/user'
import { useAdminStore } from '@/store/admin'
import { ElMessage } from 'element-plus'

const router = useRouter()
const route = useRoute()
const userStore = useUserStore()
const adminStore = useAdminStore()
const formRef = ref(null)
const loading = ref(false)
// 根据路由判断是否是管理员登录
const isAdminLogin = ref(route.path === '/admin/login')

const form = reactive({
  username: '',
  password: ''
})

const rules = {
  username: [{ required: true, message: '请输入用户名', trigger: 'blur' }],
  password: [{ required: true, message: '请输入密码', trigger: 'blur' }]
}

const handleLogin = async () => {
  await formRef.value.validate(async (valid) => {
    if (valid) {
      loading.value = true
      try {
        if (isAdminLogin.value) {
          // 管理员登录
          await adminStore.login(form.username, form.password)
          ElMessage.success('登录成功')
          router.push('/admin/dashboard')
        } else {
          // 用户登录
          await userStore.login(form.username, form.password)
          ElMessage.success('登录成功')
          router.push('/home')
        }
      } catch (error) {
        ElMessage.error(error.message || '登录失败')
      } finally {
        loading.value = false
      }
    }
  })
}
</script>

<style scoped>
.login-container {
  display: flex;
  justify-content: center;
  align-items: center;
  min-height: 100vh;
  background-image: url('@/assets/images/login-bg.jpg');
  background-size: cover;
  background-position: center;
  background-repeat: no-repeat;
  position: relative;
}

.login-container::before {
  content: '';
  position: absolute;
  top: 0;
  left: 0;
  right: 0;
  bottom: 0;
  background: rgba(0, 0, 0, 0.3);
  z-index: 0;
}

.login-card {
  width: 400px;
  position: relative;
  z-index: 1;
  background: rgba(255, 255, 255, 0.95);
  backdrop-filter: blur(10px);
}

.card-header {
  text-align: center;
}

.login-form {
  text-align: center;
}

.login-form :deep(.el-form-item__label) {
  text-align: left;
}

.login-links {
  text-align: center;
  width: 100%;
}
</style>
