<template>
  <div class="post-list">
    <el-skeleton v-if="loading" :rows="5" animated />
    <div v-else-if="posts.length === 0" class="empty">
      <el-empty description="暂无帖子" />
    </div>
    <el-row :gutter="20" v-else>
      <el-col
        v-for="(post, index) in posts"
        :key="post.id"
        :span="6"
      >
        <el-card
          class="post-item"
          :class="{ 
            'my-post': isMyPost(post),
            'confession-wall': sectionType === 2
          }"
        >
          <div class="post-image" @click="$router.push(`/post/${post.id}`)">
            <el-image
              v-if="getFirstImage(post.images)"
              :src="getFirstImage(post.images)"
              fit="cover"
              :preview-src-list="getImageList(post.images)"
              :lazy="true"
              style="width: 100%; height: 200px"
            />
            <div v-else class="no-image">暂无图片</div>
          </div>
          <div class="post-info">
            <div class="post-header" @click="$router.push(`/post/${post.id}`)">
              <h4>{{ post.title }}</h4>
              <div class="post-tags">
                <el-tag v-if="isMyPost(post)" type="success" size="small">我的</el-tag>
                <el-tag v-if="post.isTop" type="danger" size="small">置顶</el-tag>
                <el-tag v-if="post.isHot" type="warning" size="small">热门</el-tag>
                <el-tag v-if="post.status === 0" type="info" size="small">待审核</el-tag>
                <el-tag v-if="post.auditStatus === 2" type="danger" size="small">审核拒绝</el-tag>
              </div>
            </div>
            <div class="post-content" @click="$router.push(`/post/${post.id}`)">{{ post.content }}</div>
            <div class="post-footer">
              <div class="post-meta">
                <span>{{ post.isAnonymous ? '匿名' : '用户' }}</span>
                <span>{{ formatTime(post.createTime) }}</span>
              </div>
              <div class="post-stats">
                <span>浏览 {{ post.viewCount }}</span>
                <span>评论 {{ post.commentCount }}</span>
                <span>点赞 {{ post.likeCount }}</span>
              </div>
            </div>
            <div v-if="showActions" class="post-actions" @click.stop>
              <el-button size="small" @click="$emit('edit', post)">编辑</el-button>
              <el-button v-if="post.status === 1" size="small" @click="$emit('hide', post)">隐藏</el-button>
              <el-button v-else-if="post.status === 2" size="small" @click="$emit('show', post)">展示</el-button>
              <el-button size="small" type="danger" @click="$emit('delete', post)">删除</el-button>
            </div>
          </div>
        </el-card>
      </el-col>
    </el-row>
  </div>
</template>

<script setup>
import { useUserStore } from '@/store/user'
import { formatTime } from '@/utils/formatTime'

defineProps({
  posts: {
    type: Array,
    default: () => []
  },
  loading: {
    type: Boolean,
    default: false
  },
  showActions: {
    type: Boolean,
    default: false
  },
  sectionType: {
    type: Number,
    default: null
  },
  showDivider: {
    type: Boolean,
    default: false
  }
})

defineEmits(['edit', 'delete', 'hide', 'show'])

const userStore = useUserStore()

// 判断是否是当前用户发布的帖子
const isMyPost = (post) => {
  if (!userStore.isLogin || !userStore.userInfo || !post.userId) {
    return false
  }
  return post.userId === userStore.userInfo.id
}

// 获取第一张图片
const getFirstImage = (images) => {
  if (!images) return null
  try {
    const imgList = typeof images === 'string' ? JSON.parse(images) : images
    return imgList && imgList.length > 0 ? imgList[0] : null
  } catch {
    return null
  }
}

// 获取所有图片列表（用于预览）
const getImageList = (images) => {
  if (!images) return []
  try {
    const imgList = typeof images === 'string' ? JSON.parse(images) : images
    return Array.isArray(imgList) ? imgList : []
  } catch {
    return []
  }
}
</script>

<style scoped>
.post-list {
  display: flex;
  flex-direction: column;
  gap: 0;
}

.post-item {
  cursor: pointer;
  margin-bottom: 20px;
  transition: box-shadow 0.3s;
  height: 100%;
  display: flex;
  flex-direction: column;
}

.post-item:hover {
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.15);
}

.post-item.my-post {
  border-left: 4px solid #67c23a;
}

.post-image {
  margin-bottom: 10px;
}

.post-image :deep(.el-image__inner) {
  object-position: center;
}

.no-image {
  width: 100%;
  height: 200px;
  background: #f5f7fa;
  display: flex;
  align-items: center;
  justify-content: center;
  color: #909399;
}

.post-info {
  flex: 1;
  display: flex;
  flex-direction: column;
}

.post-info h4 {
  margin: 10px 0 5px 0;
  font-size: 16px;
  color: #303133;
  overflow: hidden;
  text-overflow: ellipsis;
  display: -webkit-box;
  -webkit-line-clamp: 1;
  -webkit-box-orient: vertical;
  cursor: pointer;
}

.post-header {
  display: flex;
  flex-direction: column;
  gap: 8px;
  margin-bottom: 8px;
}

.post-tags {
  display: flex;
  gap: 5px;
  flex-wrap: wrap;
}

.post-content {
  color: #909399;
  font-size: 12px;
  margin-bottom: 10px;
  overflow: hidden;
  text-overflow: ellipsis;
  display: -webkit-box;
  -webkit-line-clamp: 2;
  -webkit-box-orient: vertical;
  cursor: pointer;
  flex: 1;
}

.post-footer {
  display: flex;
  flex-direction: column;
  gap: 8px;
  padding-top: 10px;
  border-top: 1px solid #f0f0f0;
  margin-top: auto;
}

.post-meta {
  display: flex;
  gap: 10px;
  font-size: 12px;
  color: #909399;
}

.post-stats {
  display: flex;
  gap: 10px;
  font-size: 12px;
  color: #909399;
  flex-wrap: wrap;
}

.post-actions {
  display: flex;
  gap: 5px;
  margin-top: 10px;
  flex-wrap: wrap;
}

.empty {
  padding: 40px;
  text-align: center;
}

@media (max-width: 1200px) {
  .post-list :deep(.el-col) {
    width: 25% !important;
  }
}

@media (max-width: 992px) {
  .post-list :deep(.el-col) {
    width: 33.333% !important;
  }
}

@media (max-width: 768px) {
  .post-list :deep(.el-col) {
    width: 50% !important;
  }
}

@media (max-width: 576px) {
  .post-list :deep(.el-col) {
    width: 100% !important;
  }
}
</style>
