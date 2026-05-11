<template>
  <div class="users-page">
    <el-card>
      <template #header>
        <div class="card-header">
          <span>用户管理</span>
          <el-input
            v-model="keyword"
            placeholder="搜索学号/昵称"
            style="width: 200px"
            @keyup.enter="loadUsers"
          >
            <template #append>
              <el-button @click="loadUsers">搜索</el-button>
            </template>
          </el-input>
        </div>
      </template>
      <el-table :data="users" v-loading="loading" border>
        <el-table-column prop="id" label="ID" width="80" />
        <el-table-column prop="studentId" label="学号" width="120" />
        <el-table-column prop="username" label="用户名" width="120" />
        <el-table-column prop="nickname" label="昵称" width="120" />
        <el-table-column prop="status" label="状态" width="100">
          <template #default="{ row }">
            <el-tag v-if="row.status === 1" type="success">正常</el-tag>
            <el-tag v-else-if="row.status === 2" type="warning">禁言</el-tag>
            <el-tag v-else type="danger">封禁</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="postCount" label="发帖数" width="100" />
        <el-table-column prop="commentCount" label="评论数" width="100" />
        <el-table-column prop="muteEndTime" label="禁言截止时间" width="180">
          <template #default="{ row }">
            {{ row.muteEndTime ? formatDateTime(row.muteEndTime) : '-' }}
          </template>
        </el-table-column>
        <el-table-column prop="createTime" label="注册时间" width="180">
          <template #default="{ row }">
            {{ formatDateTime(row.createTime) }}
          </template>
        </el-table-column>
        <el-table-column label="操作" width="300">
          <template #default="{ row }">
            <el-button v-if="row.status === 1" size="small" @click="handleMute(row)">禁言</el-button>
            <el-button v-if="row.status === 2" size="small" type="success" @click="handleUnmute(row)">解禁</el-button>
            <el-button v-if="row.status === 1" size="small" type="danger" @click="handleBan(row)">封禁</el-button>
            <el-button v-if="row.status === 0" size="small" type="success" @click="handleUnban(row)">解封</el-button>
          </template>
        </el-table-column>
        <template #empty>
          <el-empty description="暂无用户数据" />
        </template>
      </el-table>
      <el-pagination
        v-model:current-page="current"
        v-model:page-size="size"
        :total="total"
        @current-change="loadUsers"
        style="margin-top: 20px; justify-content: center"
      />
    </el-card>

    <!-- 禁言对话框 -->
    <el-dialog v-model="showMuteDialog" title="禁言用户" width="500px">
      <el-form :model="muteForm" label-width="100px">
        <el-form-item label="禁言天数" required>
          <el-input-number v-model="muteForm.muteDays" :min="1" :max="365" style="width: 100%" />
        </el-form-item>
        <el-form-item label="禁言原因" required>
          <el-input
            v-model="muteForm.muteReason"
            type="textarea"
            :rows="4"
            placeholder="请输入禁言原因"
            maxlength="500"
            show-word-limit
          />
        </el-form-item>
        <el-form-item label="解禁时间">
          <el-text type="info">
            {{ muteForm.muteDays ? `将在 ${muteForm.muteDays} 天后自动解禁` : '' }}
          </el-text>
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="showMuteDialog = false">取消</el-button>
        <el-button type="primary" @click="handleSaveMute">确定</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { userApi } from '@/api'
import { ElMessage, ElMessageBox } from 'element-plus'
import { formatDateTime } from '@/utils/formatTime'

const users = ref([])
const loading = ref(false)
const keyword = ref('')
const current = ref(1)
const size = ref(10)
const total = ref(0)
const showMuteDialog = ref(false)
const muteForm = ref({
  userId: null,
  muteReason: '',
  muteEndTime: null,
  muteDays: 1
})

const loadUsers = async () => {
  loading.value = true
  try {
    const res = await userApi.list({
      current: current.value,
      size: size.value,
      keyword: keyword.value
    })
    users.value = res.data?.records || []
    total.value = res.data?.total || 0
  } catch (error) {
    ElMessage.error('加载用户列表失败')
    users.value = []
    total.value = 0
  } finally {
    loading.value = false
  }
}

const handleMute = (row) => {
  muteForm.value = {
    userId: row.id,
    muteReason: '',
    muteEndTime: null,
    muteDays: 1
  }
  showMuteDialog.value = true
}

const handleSaveMute = async () => {
  if (!muteForm.value.muteReason) {
    ElMessage.warning('请输入禁言原因')
    return
  }
  try {
    // 计算禁言结束时间
    const endTime = new Date()
    endTime.setDate(endTime.getDate() + muteForm.value.muteDays)
    
    await userApi.mute({
      id: muteForm.value.userId,
      muteReason: muteForm.value.muteReason,
      muteEndTime: endTime.toISOString()
    })
    ElMessage.success('禁言成功')
    showMuteDialog.value = false
    loadUsers()
  } catch (error) {
    ElMessage.error(error.response?.data?.message || '禁言失败')
  }
}

const handleUnmute = async (row) => {
  try {
    await ElMessageBox.confirm('确定要解禁该用户吗？', '提示', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'info'
    })
    await userApi.unmute(row.id)
    ElMessage.success('解禁成功')
    loadUsers()
  } catch (error) {
    if (error !== 'cancel') {
      ElMessage.error(error.response?.data?.message || '解禁失败')
    }
  }
}

const handleBan = async (row) => {
  try {
    await ElMessageBox.confirm('确定要封禁该用户吗？', '提示', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    })
    await userApi.ban(row.id)
    ElMessage.success('封禁成功')
    loadUsers()
  } catch (error) {
    if (error !== 'cancel') {
      ElMessage.error(error.response?.data?.message || '封禁失败')
    }
  }
}

const handleUnban = async (row) => {
  try {
    await ElMessageBox.confirm('确定要解封该用户吗？', '提示', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'info'
    })
    await userApi.unban(row.id)
    ElMessage.success('解封成功')
    loadUsers()
  } catch (error) {
    if (error !== 'cancel') {
      ElMessage.error(error.response?.data?.message || '解封失败')
    }
  }
}

onMounted(() => {
  loadUsers()
})
</script>

<style scoped>
.users-page {
  padding: 20px;
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}
</style>
