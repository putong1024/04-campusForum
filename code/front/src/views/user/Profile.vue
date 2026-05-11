<template>
  <div class="profile-page">
      <el-row :gutter="20">
        <el-col :span="6">
          <el-card>
            <div class="user-info">
              <el-avatar :src="userInfo?.avatar" :size="100" />
              <h3>{{ userInfo?.nickname }}</h3>
              <p>{{ userInfo?.signature || '这个人很懒，什么都没有留下' }}</p>
              <div class="user-actions">
                <el-button type="primary" @click="editDialogVisible = true">编辑资料</el-button>
                <el-button @click="passwordDialogVisible = true">修改密码</el-button>
              </div>
            </div>
          </el-card>
        </el-col>
        <el-col :span="18">
          <el-tabs v-model="activeTab" @tab-change="handleTabChange">
            <el-tab-pane label="我的帖子" name="posts">
              <post-list 
                :posts="myPosts" 
                :loading="loading" 
                :show-actions="true"
                @edit="handleEditPost"
                @delete="handleDeletePost"
                @hide="handleHidePost"
                @show="handleShowPost"
              />
              <el-pagination
                v-model:current-page="postsCurrent"
                v-model:page-size="postsSize"
                :total="postsTotal"
                @current-change="loadMyPosts"
                style="margin-top: 20px; justify-content: center"
              />
            </el-tab-pane>
            <el-tab-pane label="参与的帖子" name="participated">
              <post-list :posts="participatedPosts" :loading="participatedLoading" />
              <el-pagination
                v-model:current-page="participatedCurrent"
                v-model:page-size="participatedSize"
                :total="participatedTotal"
                @current-change="loadParticipatedPosts"
                style="margin-top: 20px; justify-content: center"
              />
            </el-tab-pane>
            <el-tab-pane label="我的收藏" name="favorites">
              <post-list :posts="myFavorites" :loading="favoritesLoading" />
              <el-pagination
                v-model:current-page="favoritesCurrent"
                v-model:page-size="favoritesSize"
                :total="favoritesTotal"
                @current-change="loadFavorites"
                style="margin-top: 20px; justify-content: center"
              />
            </el-tab-pane>
            <el-tab-pane label="关注" name="following">
              <div class="user-list">
                <div v-for="user in followingList" :key="user.id" class="user-item">
                  <el-avatar :src="user.avatar" :size="50" />
                  <div class="user-info-item">
                    <div class="user-name">{{ user.nickname }}</div>
                    <div class="user-meta">{{ user.studentId || user.username }}</div>
                  </div>
                </div>
                <el-empty v-if="followingList.length === 0" description="暂无关注" />
              </div>
              <el-pagination
                v-model:current-page="followingCurrent"
                v-model:page-size="followingSize"
                :total="followingTotal"
                @current-change="loadFollowing"
                style="margin-top: 20px; justify-content: center"
              />
            </el-tab-pane>
            <el-tab-pane label="粉丝" name="followers">
              <div class="user-list">
                <div v-for="user in followersList" :key="user.id" class="user-item">
                  <el-avatar :src="user.avatar" :size="50" />
                  <div class="user-info-item">
                    <div class="user-name">{{ user.nickname }}</div>
                    <div class="user-meta">{{ user.studentId || user.username }}</div>
                  </div>
                </div>
                <el-empty v-if="followersList.length === 0" description="暂无粉丝" />
              </div>
              <el-pagination
                v-model:current-page="followersCurrent"
                v-model:page-size="followersSize"
                :total="followersTotal"
                @current-change="loadFollowers"
                style="margin-top: 20px; justify-content: center"
              />
            </el-tab-pane>
          </el-tabs>
        </el-col>
      </el-row>

      <!-- 编辑资料对话框 -->
      <el-dialog v-model="editDialogVisible" title="编辑资料" width="600px">
        <el-form :model="editForm" label-width="100px">
          <el-form-item label="头像">
            <div class="avatar-upload">
              <el-avatar :src="editForm.avatar" :size="100" />
              <el-upload
                :http-request="handleAvatarUpload"
                :show-file-list="false"
                :before-upload="beforeAvatarUpload"
                class="avatar-uploader"
              >
                <el-button type="primary" size="small" style="margin-top: 10px">更换头像</el-button>
              </el-upload>
            </div>
          </el-form-item>
          <el-form-item label="昵称">
            <el-input v-model="editForm.nickname" />
          </el-form-item>
          <el-form-item label="个性签名">
            <el-input v-model="editForm.signature" type="textarea" :rows="3" />
          </el-form-item>
          <el-form-item label="邮箱">
            <el-input v-model="editForm.email" />
          </el-form-item>
          <el-form-item label="手机号">
            <el-input v-model="editForm.phone" />
          </el-form-item>
        </el-form>
        <template #footer>
          <el-button @click="editDialogVisible = false">取消</el-button>
          <el-button type="primary" @click="handleUpdate">保存</el-button>
        </template>
      </el-dialog>

      <!-- 编辑帖子对话框 -->
      <el-dialog v-model="editPostDialogVisible" title="编辑帖子" width="800px">
        <el-form :model="editPostForm" label-width="100px">
          <el-form-item label="标题" required>
            <el-input v-model="editPostForm.title" placeholder="请输入标题" />
          </el-form-item>
          <el-form-item label="内容" required>
            <el-input
              v-model="editPostForm.content"
              type="textarea"
              :rows="10"
              placeholder="请输入内容"
            />
          </el-form-item>
          <el-form-item label="图片">
            <image-upload v-model="editPostForm.images" :max-count="9" />
          </el-form-item>
        </el-form>
        <template #footer>
          <el-button @click="editPostDialogVisible = false">取消</el-button>
          <el-button type="primary" @click="handleUpdatePost">保存</el-button>
        </template>
      </el-dialog>

      <!-- 修改密码对话框 -->
      <el-dialog v-model="passwordDialogVisible" title="修改密码" width="500px">
        <el-form :model="passwordForm" :rules="passwordRules" ref="passwordFormRef" label-width="100px">
          <el-form-item label="原密码" prop="oldPassword">
            <el-input v-model="passwordForm.oldPassword" type="password" show-password />
          </el-form-item>
          <el-form-item label="新密码" prop="newPassword">
            <el-input v-model="passwordForm.newPassword" type="password" show-password />
          </el-form-item>
          <el-form-item label="确认密码" prop="confirmPassword">
            <el-input v-model="passwordForm.confirmPassword" type="password" show-password />
          </el-form-item>
        </el-form>
        <template #footer>
          <el-button @click="passwordDialogVisible = false">取消</el-button>
          <el-button type="primary" @click="handlePasswordUpdate">保存</el-button>
        </template>
      </el-dialog>
    </div>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import PostList from '@/components/PostList.vue'
import ImageUpload from '@/components/ImageUpload.vue'
import { useUserStore } from '@/store/user'
import { userApi, postApi, postFavoriteApi, fileApi, userFollowApi } from '@/api'
import { ElMessage, ElMessageBox } from 'element-plus'

const userStore = useUserStore()
const userInfo = computed(() => userStore.userInfo)
const activeTab = ref('posts')
const myPosts = ref([])
const loading = ref(false)
const postsCurrent = ref(1)
const postsSize = ref(10)
const postsTotal = ref(0)
const myFavorites = ref([])
const favoritesLoading = ref(false)
const favoritesCurrent = ref(1)
const favoritesSize = ref(10)
const favoritesTotal = ref(0)
const participatedPosts = ref([])
const participatedLoading = ref(false)
const participatedCurrent = ref(1)
const participatedSize = ref(10)
const participatedTotal = ref(0)
const followingList = ref([])
const followingCurrent = ref(1)
const followingSize = ref(10)
const followingTotal = ref(0)
const followersList = ref([])
const followersCurrent = ref(1)
const followersSize = ref(10)
const followersTotal = ref(0)
const editPostDialogVisible = ref(false)
const editPostForm = ref({
  id: null,
  sectionId: null,
  title: '',
  content: '',
  images: [],
  isAnonymous: 0
})
const editDialogVisible = ref(false)
const passwordDialogVisible = ref(false)
const passwordFormRef = ref(null)
const editForm = ref({
  nickname: '',
  signature: '',
  email: '',
  phone: '',
  avatar: ''
})
const passwordForm = ref({
  oldPassword: '',
  newPassword: '',
  confirmPassword: ''
})

const validateConfirmPassword = (rule, value, callback) => {
  if (value !== passwordForm.value.newPassword) {
    callback(new Error('两次输入的密码不一致'))
  } else {
    callback()
  }
}

const passwordRules = {
  oldPassword: [{ required: true, message: '请输入原密码', trigger: 'blur' }],
  newPassword: [
    { required: true, message: '请输入新密码', trigger: 'blur' },
    { min: 6, message: '密码长度不能少于6位', trigger: 'blur' }
  ],
  confirmPassword: [
    { required: true, message: '请再次输入密码', trigger: 'blur' },
    { validator: validateConfirmPassword, trigger: 'blur' }
  ]
}

const loadMyPosts = async () => {
  if (!userStore.isLogin) {
    return
  }
  loading.value = true
  try {
    const res = await postApi.getMyPosts({ 
      current: postsCurrent.value, 
      size: postsSize.value
    })
    myPosts.value = res.data.records
    postsTotal.value = res.data.total
  } catch (error) {
    console.error('加载我的帖子失败', error)
    ElMessage.error('加载我的帖子失败')
  } finally {
    loading.value = false
  }
}

const handleEditPost = (post) => {
  editPostForm.value = {
    id: post.id,
    sectionId: post.sectionId,
    title: post.title,
    content: post.content,
    images: post.images ? (typeof post.images === 'string' ? JSON.parse(post.images) : post.images) : [],
    isAnonymous: post.isAnonymous || 0
  }
  editPostDialogVisible.value = true
}

const handleDeletePost = async (post) => {
  try {
    await ElMessageBox.confirm('确定要删除这篇帖子吗？删除后无法恢复。', '确认删除', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    })
    await postApi.delete(post.id)
    ElMessage.success('删除成功')
    loadMyPosts()
  } catch (error) {
    if (error !== 'cancel') {
      ElMessage.error('删除失败')
    }
  }
}

const handleHidePost = async (post) => {
  try {
    await postApi.hide(post.id)
    ElMessage.success('已隐藏')
    loadMyPosts()
  } catch (error) {
    ElMessage.error('操作失败')
  }
}

const handleShowPost = async (post) => {
  try {
    await postApi.show(post.id)
    ElMessage.success('已展示')
    loadMyPosts()
  } catch (error) {
    ElMessage.error('操作失败')
  }
}

const handleUpdatePost = async () => {
  if (!editPostForm.value.title.trim()) {
    ElMessage.warning('请输入标题')
    return
  }
  if (!editPostForm.value.content.trim()) {
    ElMessage.warning('请输入内容')
    return
  }
  try {
    const updateData = {
      ...editPostForm.value,
      images: editPostForm.value.images && editPostForm.value.images.length > 0 
        ? JSON.stringify(editPostForm.value.images) 
        : null
    }
    await postApi.update(updateData)
    ElMessage.success('编辑成功，等待重新审核')
    editPostDialogVisible.value = false
    loadMyPosts()
  } catch (error) {
    ElMessage.error('编辑失败')
  }
}

const loadFavorites = async () => {
  favoritesLoading.value = true
  try {
    const res = await postFavoriteApi.getMyFavorites({
      current: favoritesCurrent.value,
      size: favoritesSize.value
    })
    myFavorites.value = res.data.records
    favoritesTotal.value = res.data.total
  } catch (error) {
    console.error('加载我的收藏失败', error)
  } finally {
    favoritesLoading.value = false
  }
}

const beforeAvatarUpload = (file) => {
  const isImage = file.type.startsWith('image/')
  const isLt2M = file.size / 1024 / 1024 < 2

  if (!isImage) {
    ElMessage.error('只能上传图片文件!')
    return false
  }
  if (!isLt2M) {
    ElMessage.error('图片大小不能超过 2MB!')
    return false
  }
  return true
}

const handleAvatarUpload = async (options) => {
  try {
    const res = await fileApi.uploadImage(options.file)
    if (res.code === 200) {
      editForm.value.avatar = res.data
      ElMessage.success('头像上传成功')
    } else {
      ElMessage.error(res.message || '上传失败')
    }
  } catch (error) {
    console.error('头像上传失败:', error)
    const errorMsg = error.response?.data?.message || error.message || '上传失败，请检查网络连接或联系管理员'
    ElMessage.error(errorMsg)
  }
}

const handleUpdate = async () => {
  try {
    await userApi.update(editForm.value)
    ElMessage.success('更新成功')
    editDialogVisible.value = false
    // 重新获取用户信息
    const res = await userApi.getInfo()
    userStore.setUserInfo({ ...res.data, type: 'user' })
  } catch (error) {
    ElMessage.error('更新失败')
  }
}

const handlePasswordUpdate = async () => {
  await passwordFormRef.value.validate(async (valid) => {
    if (valid) {
      try {
        await userApi.update({
          password: passwordForm.value.newPassword,
          oldPassword: passwordForm.value.oldPassword
        })
        ElMessage.success('密码修改成功')
        passwordDialogVisible.value = false
        passwordForm.value = {
          oldPassword: '',
          newPassword: '',
          confirmPassword: ''
        }
      } catch (error) {
        ElMessage.error(error.message || '密码修改失败')
      }
    }
  })
}

const loadParticipatedPosts = async () => {
  participatedLoading.value = true
  try {
    const res = await postApi.getParticipatedPosts({
      current: participatedCurrent.value,
      size: participatedSize.value
    })
    participatedPosts.value = res.data.records
    participatedTotal.value = res.data.total
  } catch (error) {
    console.error('加载参与的帖子失败', error)
  } finally {
    participatedLoading.value = false
  }
}

const loadFollowing = async () => {
  try {
    const res = await userFollowApi.getFollowing({
      current: followingCurrent.value,
      size: followingSize.value
    })
    followingList.value = res.data.records
    followingTotal.value = res.data.total
  } catch (error) {
    console.error('加载关注列表失败', error)
  }
}

const loadFollowers = async () => {
  try {
    const res = await userFollowApi.getFollowers({
      current: followersCurrent.value,
      size: followersSize.value
    })
    followersList.value = res.data.records
    followersTotal.value = res.data.total
  } catch (error) {
    console.error('加载粉丝列表失败', error)
  }
}

const handleTabChange = (tab) => {
  if (tab === 'posts') {
    loadMyPosts()
  } else if (tab === 'favorites' && myFavorites.value.length === 0) {
    loadFavorites()
  } else if (tab === 'participated' && participatedPosts.value.length === 0) {
    loadParticipatedPosts()
  } else if (tab === 'following' && followingList.value.length === 0) {
    loadFollowing()
  } else if (tab === 'followers' && followersList.value.length === 0) {
    loadFollowers()
  }
}

onMounted(() => {
  if (userInfo.value) {
    editForm.value = {
      nickname: userInfo.value.nickname || '',
      signature: userInfo.value.signature || '',
      email: userInfo.value.email || '',
      phone: userInfo.value.phone || '',
      avatar: userInfo.value.avatar || ''
    }
  }
  loadMyPosts()
})
</script>

<style scoped>
.profile-page {
  padding: 20px 0;
  width: 100%;
  box-sizing: border-box;
}

.user-info {
  text-align: center;
}

.user-info h3 {
  margin: 15px 0 10px 0;
}

.user-info p {
  color: #909399;
  margin-bottom: 20px;
}

.user-actions {
  display: flex;
  flex-direction: row;
  gap: 10px;
  margin-top: 20px;
  justify-content: center;
}

.user-actions .el-button {
  flex: 1;
  min-width: 0;
}

.avatar-upload {
  display: flex;
  flex-direction: column;
  align-items: center;
}

.avatar-uploader {
  margin-top: 10px;
}

.empty {
  padding: 40px;
  text-align: center;
  color: #909399;
}

.user-list {
  display: flex;
  flex-direction: column;
  gap: 15px;
}

.user-item {
  display: flex;
  align-items: center;
  gap: 15px;
  padding: 15px;
  border: 1px solid #e4e7ed;
  border-radius: 4px;
}

.user-info-item {
  flex: 1;
}

.user-name {
  font-weight: bold;
  margin-bottom: 5px;
}

.user-meta {
  font-size: 12px;
  color: #909399;
}

@media (max-width: 768px) {
  .profile-page {
    padding: 10px;
  }
}
</style>
