<template>
  <div class="section-page">
    <el-card>
      <template #header>
        <div class="section-header">
          <h2>{{ sectionName }}</h2>
          <el-button v-if="userStore.isLogin" type="primary" @click="$router.push({ path: '/publish', query: { sectionId: sectionId } })">
            发布帖子
          </el-button>
        </div>
      </template>
      <post-list :posts="posts" :loading="loading" :section-type="sectionType" />
      <el-pagination
        v-model:current-page="current"
        v-model:page-size="size"
        :total="total"
        @current-change="loadPosts"
        style="margin-top: 20px; justify-content: center"
      />
    </el-card>
  </div>
</template>

<script setup>
import { ref, computed, onMounted, watch } from 'vue'
import { useRoute } from 'vue-router'
import { useUserStore } from '@/store/user'
import PostList from '@/components/PostList.vue'
import { postApi, sectionApi } from '@/api'

const route = useRoute()
const userStore = useUserStore()
const sectionId = computed(() => route.params.id)
const sectionName = ref('')
const sectionType = ref(null) // 板块类型：1-普通板块，2-表白墙板块
const posts = ref([])
const loading = ref(false)
const current = ref(1)
const size = ref(10)
const total = ref(0)

const loadSection = async () => {
  try {
    const res = await sectionApi.getEnabled()
    const section = res.data.find(s => s.id == sectionId.value)
    if (section) {
      sectionName.value = section.name
      sectionType.value = section.type
    }
  } catch (error) {
    console.error('加载板块信息失败', error)
  }
}

const loadPosts = async () => {
  loading.value = true
  try {
    const res = await postApi.page({
      current: current.value,
      size: size.value,
      sectionId: sectionId.value
    })
    posts.value = res.data.records
    total.value = res.data.total
  } catch (error) {
    console.error('加载帖子失败', error)
  } finally {
    loading.value = false
  }
}

// 监听路由参数变化，确保切换不同板块时重新加载数据
watch(() => route.params.id, (newId, oldId) => {
  if (newId && newId !== oldId) {
    current.value = 1
    sectionName.value = ''
    posts.value = []
    total.value = 0
    loadSection()
    loadPosts()
  }
}, { immediate: false })

// 监听路由路径变化，确保从其他页面切换过来时重新加载
watch(() => route.path, (newPath) => {
  if (newPath.startsWith('/section/')) {
    current.value = 1
    sectionName.value = ''
    posts.value = []
    total.value = 0
    loadSection()
    loadPosts()
  }
})

onMounted(() => {
  loadSection()
  loadPosts()
})
</script>

<style scoped>
.section-page {
  padding: 20px 0;
  width: 100%;
  box-sizing: border-box;
}

.section-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.section-header h2 {
  margin: 0;
}

@media (max-width: 768px) {
  .section-header {
    flex-direction: column;
    align-items: flex-start;
    gap: 10px;
  }
  
  .section-header .el-button {
    width: 100%;
  }
}
</style>
