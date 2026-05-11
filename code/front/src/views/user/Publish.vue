<template>
  <div class="publish-page">
      <el-card>
        <template #header>
          <h2>{{ isEditMode ? '编辑帖子' : '发布帖子' }}</h2>
        </template>
        <el-form :model="form" label-width="100px">
          <el-form-item label="选择板块" required>
            <el-select v-model="form.sectionId" placeholder="请选择板块" style="width: 100%">
              <el-option
                v-for="section in sections"
                :key="section.id"
                :label="section.name"
                :value="section.id"
              />
            </el-select>
          </el-form-item>
          <el-form-item label="标题" required>
            <el-input v-model="form.title" placeholder="请输入标题" />
          </el-form-item>
          <el-form-item label="内容" required>
            <el-input
              v-model="form.content"
              type="textarea"
              :rows="10"
              placeholder="请输入内容"
            />
          </el-form-item>
          <el-form-item label="图片">
            <image-upload v-model="form.images" :max-count="9" />
          </el-form-item>
          <el-form-item v-if="isConfessionWall" label="匿名发布">
            <el-radio-group v-model="form.isAnonymous" :disabled="isForceAnonymous">
              <el-radio :label="0">实名</el-radio>
              <el-radio :label="1">匿名</el-radio>
            </el-radio-group>
            <div v-if="isForceAnonymous" style="color: #909399; font-size: 12px; margin-top: 5px;">
              该板块已配置为强制匿名，所有帖子将匿名发布
            </div>
            <div v-else style="color: #909399; font-size: 12px; margin-top: 5px;">
              选择匿名后，您的身份将被隐藏
            </div>
          </el-form-item>
          <el-form-item>
            <el-button type="primary" @click="handlePublish" :loading="loading">{{ isEditMode ? '保存' : '发布' }}</el-button>
            <el-button @click="$router.back()">取消</el-button>
          </el-form-item>
        </el-form>
      </el-card>
    </div>
</template>

<script setup>
import { ref, reactive, computed, onMounted, watch } from 'vue'
import { useRouter, useRoute } from 'vue-router'
import { useUserStore } from '@/store/user'
import ImageUpload from '@/components/ImageUpload.vue'
import { postApi, sectionApi } from '@/api'
import { ElMessage } from 'element-plus'

const router = useRouter()
const route = useRoute()
const userStore = useUserStore()
const sections = ref([])
const loading = ref(false)

const form = reactive({
  id: null,
  sectionId: null,
  title: '',
  content: '',
  images: [],
  isAnonymous: 0 // 0-非匿名，1-匿名
})

const isEditMode = computed(() => !!form.id)

// 当前选中的板块信息
const currentSection = computed(() => {
  if (!form.sectionId) return null
  return sections.value.find(s => s.id === form.sectionId)
})

// 是否为支持匿名选择的板块（表白墙或讨论贴）
const isConfessionWall = computed(() => {
  return currentSection.value?.type === 2
})

// 是否强制匿名
const isForceAnonymous = computed(() => {
  return currentSection.value?.isAnonymous === 1
})

// 监听板块变化，如果强制匿名则自动设置为匿名
watch(() => form.sectionId, (newSectionId) => {
  const section = sections.value.find(s => s.id === newSectionId)
  if (section && section.isAnonymous === 1) {
    // 强制匿名板块，自动设置为匿名
    form.isAnonymous = 1
  } else if (section && section.type === 2 && section.isAnonymous === 1) {
    // 表白墙板块（强制匿名），默认匿名
    form.isAnonymous = 1
  } else if (section && section.type === 2 && section.isAnonymous === 0) {
    // 讨论贴板块（不强制匿名），默认不匿名，但允许用户选择
    form.isAnonymous = 0
  } else {
    form.isAnonymous = 0
  }
})

const loadSections = async () => {
  try {
    const res = await sectionApi.getEnabled()
    sections.value = res.data
  } catch (error) {
    ElMessage.error('加载板块列表失败')
  }
}

const loadPost = async (postId) => {
  try {
    const res = await postApi.getById(postId)
    const post = res.data
    form.id = post.id
    form.sectionId = post.sectionId
    form.title = post.title
    form.content = post.content
    form.images = post.images ? (typeof post.images === 'string' ? JSON.parse(post.images) : post.images) : []
    form.isAnonymous = post.isAnonymous || 0
  } catch (error) {
    ElMessage.error('加载帖子失败')
    router.back()
  }
}

const handlePublish = async () => {
  if (!form.sectionId) {
    ElMessage.warning('请选择板块')
    return
  }
  if (!form.title.trim()) {
    ElMessage.warning('请输入标题')
    return
  }
  if (!form.content.trim()) {
    ElMessage.warning('请输入内容')
    return
  }
  loading.value = true
  try {
    const publishData = {
      ...form,
      images: form.images && form.images.length > 0 ? JSON.stringify(form.images) : null,
      isAnonymous: form.isAnonymous || 0
    }
    if (isEditMode.value) {
      await postApi.update(publishData)
      ElMessage.success('编辑成功，等待重新审核')
    } else {
      await postApi.publish(publishData)
      ElMessage.success('发布成功，等待审核')
    }
    router.push('/home')
  } catch (error) {
    ElMessage.error(isEditMode.value ? '编辑失败' : '发布失败')
  } finally {
    loading.value = false
  }
}

onMounted(async () => {
  if (!userStore.isLogin) {
    ElMessage.warning('请先登录')
    router.push('/login')
    return
  }
  await loadSections()
  // 如果是编辑模式，加载帖子内容
  const postId = route.query.postId
  if (postId) {
    await loadPost(postId)
  } else {
    // 如果从section页面跳转过来，自动选择板块
    const sectionId = route.query.sectionId
    if (sectionId) {
      form.sectionId = parseInt(sectionId)
    }
  }
})
</script>

<style scoped>
.publish-page {
  padding: 20px 0;
  width: 100%;
  max-width: 800px;
  margin: 0 auto;
  box-sizing: border-box;
}
</style>
