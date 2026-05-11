<template>
  <div class="file-upload">
    <el-upload
      :http-request="handleUpload"
      :before-upload="beforeUpload"
      :file-list="fileList"
      list-type="text"
      :limit="maxCount"
      :on-exceed="handleExceed"
      :on-remove="handleRemove"
    >
      <el-button type="primary">
        <el-icon><Upload /></el-icon>
        上传文件
      </el-button>
      <template #tip>
        <div class="el-upload__tip">
          支持上传文档、PDF、压缩包等文件，单个文件不超过50MB
        </div>
      </template>
    </el-upload>
  </div>
</template>

<script setup>
import { ref, watch } from 'vue'
import { ElMessage } from 'element-plus'
import { Upload } from '@element-plus/icons-vue'
import { fileApi } from '@/api'

const props = defineProps({
  modelValue: {
    type: Array,
    default: () => []
  },
  maxCount: {
    type: Number,
    default: 10
  }
})

const emit = defineEmits(['update:modelValue'])

const fileList = ref([])

// 监听modelValue变化，更新fileList
watch(() => props.modelValue, (newVal) => {
  if (newVal && newVal.length > 0) {
    fileList.value = newVal.map((url, index) => {
      const fileName = url.split('/').pop()
      return {
        url,
        name: fileName,
        uid: Date.now() + index + Math.random()
      }
    })
  } else {
    fileList.value = []
  }
}, { immediate: true })

const beforeUpload = (file) => {
  const isLt50M = file.size / 1024 / 1024 < 50
  if (!isLt50M) {
    ElMessage.error('文件大小不能超过 50MB!')
    return false
  }
  return true
}

const handleUpload = async (options) => {
  try {
    const res = await fileApi.uploadFile(options.file)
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
  ElMessage.warning(`最多只能上传${props.maxCount}个文件`)
}

const handleRemove = (file) => {
  const url = file.url
  const currentList = props.modelValue || []
  emit('update:modelValue', currentList.filter(item => item !== url))
}
</script>

<style scoped>
.file-upload {
  width: 100%;
}
</style>
