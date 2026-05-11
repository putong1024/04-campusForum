<template>
  <div class="image-upload">
    <el-upload
      :http-request="handleUpload"
      :before-upload="beforeUpload"
      :file-list="fileList"
      list-type="picture-card"
      :limit="maxCount"
      :on-exceed="handleExceed"
      :on-remove="handleRemove"
    >
      <el-icon><Plus /></el-icon>
    </el-upload>
    <div v-if="fileList.length > 0" class="file-preview">
      <div v-for="file in fileList" :key="file.uid" class="file-item">
        <el-image
          v-if="!isVideo(file.url)"
          :src="file.url"
          fit="cover"
          class="preview-image"
        />
        <video
          v-else
          :src="file.url"
          controls
          class="preview-video"
        />
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, watch } from 'vue'
import { ElMessage } from 'element-plus'
import { Plus } from '@element-plus/icons-vue'
import { fileApi } from '@/api'

// 判断是否为视频
const isVideo = (url) => {
  return url && (url.endsWith('.mp4') || url.endsWith('.avi') || url.endsWith('.mov') || url.endsWith('.wmv') || url.includes('video'))
}

const props = defineProps({
  modelValue: {
    type: Array,
    default: () => []
  },
  maxCount: {
    type: Number,
    default: 9
  }
})

const emit = defineEmits(['update:modelValue'])

const fileList = ref([])

// 监听modelValue变化，更新fileList
watch(() => props.modelValue, (newVal) => {
  if (newVal && newVal.length > 0) {
    fileList.value = newVal.map((url, index) => ({
      url,
      name: url.split('/').pop(),
      uid: Date.now() + index + Math.random()
    }))
  } else {
    fileList.value = []
  }
}, { immediate: true })

const beforeUpload = (file) => {
  const isImage = file.type.startsWith('image/')
  const isVideo = file.type.startsWith('video/')
  const isLt50M = file.size / 1024 / 1024 < 50

  if (!isImage && !isVideo) {
    ElMessage.error('只能上传图片或视频文件!')
    return false
  }
  if (!isLt50M) {
    ElMessage.error('文件大小不能超过 50MB!')
    return false
  }
  return true
}

const handleUpload = async (options) => {
  try {
    const isVideo = options.file.type.startsWith('video/')
    const res = isVideo 
      ? await fileApi.uploadFile(options.file)
      : await fileApi.uploadImage(options.file)
    if (res.code === 200) {
      const url = res.data
      const currentList = props.modelValue || []
      emit('update:modelValue', [...currentList, url])
      ElMessage.success('上传成功')
    } else {
      ElMessage.error(res.message || '上传失败')
    }
  } catch (error) {
    console.error('上传失败:', error)
    const errorMsg = error.response?.data?.message || error.message || '上传失败，请检查网络连接或联系管理员'
    ElMessage.error(errorMsg)
  }
}

const handleExceed = () => {
  ElMessage.warning(`最多只能上传${props.maxCount}张图片`)
}

const handleRemove = (file) => {
  const url = file.url
  const currentList = props.modelValue || []
  emit('update:modelValue', currentList.filter(item => item !== url))
}
</script>

<style scoped>
.image-upload :deep(.el-upload-list--picture-card) {
  display: flex;
  flex-wrap: wrap;
}

.file-preview {
  display: flex;
  flex-wrap: wrap;
  gap: 10px;
  margin-top: 10px;
}

.file-item {
  width: 100px;
  height: 100px;
  border-radius: 4px;
  overflow: hidden;
  border: 1px solid #dcdfe6;
}

.preview-image,
.preview-video {
  width: 100%;
  height: 100%;
  object-fit: cover;
}
</style>
