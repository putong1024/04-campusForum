<template>
  <div class="mention-textarea-wrapper" ref="wrapperRef">
    <el-input
      ref="inputRef"
      v-model="inputValue"
      type="textarea"
      v-bind="$attrs"
      @input="handleInput"
      @keydown="handleKeydown"
      @blur="handleBlur"
    />
    <!-- 用户提示下拉列表 -->
    <div
      v-if="showMentionList && mentionUsers.length > 0"
      class="mention-dropdown"
      :style="dropdownStyle"
    >
      <div
        v-for="(user, index) in mentionUsers"
        :key="user.id"
        class="mention-item"
        :class="{ active: selectedIndex === index }"
        @click="selectUser(user)"
        @mouseenter="selectedIndex = index"
      >
        <div class="mention-item-content">
          <span class="mention-username">{{ user.nickname || user.username }}</span>
          <span class="mention-student-id" v-if="user.studentId">({{ user.studentId }})</span>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, computed, watch, nextTick } from 'vue'
import { userSearchApi } from '@/api'

// 简单的防抖函数
const debounce = (func, wait) => {
  let timeout
  return function executedFunction(...args) {
    const later = () => {
      clearTimeout(timeout)
      func(...args)
    }
    clearTimeout(timeout)
    timeout = setTimeout(later, wait)
  }
}

const props = defineProps({
  modelValue: {
    type: String,
    default: ''
  }
})

const emit = defineEmits(['update:modelValue'])

const inputValue = computed({
  get: () => props.modelValue,
  set: (val) => emit('update:modelValue', val)
})

const wrapperRef = ref(null)
const inputRef = ref(null)
const showMentionList = ref(false)
const mentionUsers = ref([])
const selectedIndex = ref(0)
const mentionStart = ref(-1) // @符号在文本中的位置
const searchKeyword = ref('')
const dropdownStyle = ref({})

// 防抖搜索
const searchUsers = debounce(async (keyword) => {
  if (!keyword || keyword.trim().length === 0) {
    mentionUsers.value = []
    showMentionList.value = false
    return
  }
  
  try {
    const res = await userSearchApi.search({
      keyword: keyword.trim(),
      current: 1,
      size: 10
    })
    
    if (res.data && res.data.records) {
      mentionUsers.value = res.data.records
      selectedIndex.value = 0
      showMentionList.value = true
      updateDropdownPosition()
    } else {
      mentionUsers.value = []
      showMentionList.value = false
    }
  } catch (error) {
    console.error('搜索用户失败', error)
    mentionUsers.value = []
    showMentionList.value = false
  }
}, 300)

// 更新下拉列表位置
const updateDropdownPosition = async () => {
  await nextTick()
  if (!inputRef.value || !wrapperRef.value) return
  
  const textarea = inputRef.value.$el?.querySelector('textarea')
  if (!textarea) return
  
  // 获取textarea的位置和样式
  const textareaRect = textarea.getBoundingClientRect()
  const wrapperRect = wrapperRef.value.getBoundingClientRect()
  const textareaStyle = window.getComputedStyle(textarea)
  
  // 计算@符号所在的行
  const textBeforeMention = inputValue.value.substring(0, mentionStart.value)
  const lines = textBeforeMention.split('\n')
  const lineNumber = lines.length - 1
  const lastLine = textBeforeMention.substring(textBeforeMention.lastIndexOf('\n') + 1)
  
  // 使用canvas测量文本宽度（更准确）
  const canvas = document.createElement('canvas')
  const context = canvas.getContext('2d')
  context.font = `${textareaStyle.fontSize} ${textareaStyle.fontFamily}`
  const textWidth = context.measureText(lastLine).width
  
  const lineHeight = parseFloat(textareaStyle.lineHeight) || 20
  const paddingLeft = parseFloat(textareaStyle.paddingLeft) || 0
  const paddingTop = parseFloat(textareaStyle.paddingTop) || 0
  
  // 计算相对于wrapper的位置
  const x = paddingLeft + textWidth
  const y = paddingTop + lineNumber * lineHeight + lineHeight
  
  dropdownStyle.value = {
    position: 'absolute',
    top: `${y}px`,
    left: `${x}px`,
    zIndex: 1000,
    maxWidth: `${textareaRect.width - x - 10}px`
  }
}

// 处理输入
const handleInput = (value) => {
  const text = value
  const textarea = inputRef.value?.$el?.querySelector('textarea')
  const cursorPos = textarea?.selectionStart || text.length
  
  // 查找光标前的@符号
  const textBeforeCursor = text.substring(0, cursorPos)
  const lastAtIndex = textBeforeCursor.lastIndexOf('@')
  
  if (lastAtIndex !== -1) {
    // 检查@后面是否有空格或换行，如果有则关闭提示
    const textAfterAt = textBeforeCursor.substring(lastAtIndex + 1)
    if (textAfterAt.includes(' ') || textAfterAt.includes('\n')) {
      showMentionList.value = false
      mentionStart.value = -1
      return
    }
    
    // 提取@后面的关键词
    const keyword = textAfterAt
    mentionStart.value = lastAtIndex
    searchKeyword.value = keyword
    searchUsers(keyword)
    
    // 更新位置
    nextTick(() => {
      updateDropdownPosition()
    })
  } else {
    showMentionList.value = false
    mentionStart.value = -1
  }
}

// 处理键盘事件
const handleKeydown = (e) => {
  if (!showMentionList.value || mentionUsers.value.length === 0) {
    return
  }
  
  if (e.key === 'ArrowDown') {
    e.preventDefault()
    selectedIndex.value = (selectedIndex.value + 1) % mentionUsers.value.length
  } else if (e.key === 'ArrowUp') {
    e.preventDefault()
    selectedIndex.value = selectedIndex.value === 0 
      ? mentionUsers.value.length - 1 
      : selectedIndex.value - 1
  } else if (e.key === 'Enter' || e.key === 'Tab') {
    e.preventDefault()
    if (mentionUsers.value[selectedIndex.value]) {
      selectUser(mentionUsers.value[selectedIndex.value])
    }
  } else if (e.key === 'Escape') {
    showMentionList.value = false
  }
}

// 选择用户
const selectUser = (user) => {
  if (mentionStart.value === -1) return
  
  const text = inputValue.value
  const textBeforeMention = text.substring(0, mentionStart.value)
  const textAfterMention = text.substring(mentionStart.value)
  
  // 找到@后面到空格或换行的位置
  const match = textAfterMention.match(/^@[^\s\n]*/)
  if (!match) return
  
  const mentionText = match[0]
  const restText = textAfterMention.substring(mentionText.length)
  
  // 插入@用户名（优先使用昵称，其次用户名）
  const mentionName = user.nickname || user.username
  const newText = textBeforeMention + '@' + mentionName + ' ' + restText
  
  inputValue.value = newText
  showMentionList.value = false
  mentionStart.value = -1
  
  // 设置光标位置
  nextTick(() => {
    const textarea = inputRef.value?.$el?.querySelector('textarea')
    if (textarea) {
      const cursorPos = textBeforeMention.length + mentionName.length + 2 // @ + 用户名 + 空格
      textarea.setSelectionRange(cursorPos, cursorPos)
      textarea.focus()
    }
  })
}

// 处理失焦
const handleBlur = (e) => {
  // 延迟关闭，以便点击下拉列表时不会立即关闭
  setTimeout(() => {
    showMentionList.value = false
  }, 200)
}

// 监听输入值变化
watch(() => props.modelValue, (newVal) => {
  if (newVal !== inputValue.value) {
    inputValue.value = newVal
  }
})
</script>

<style scoped>
.mention-textarea-wrapper {
  position: relative;
  width: 100%;
}

.mention-dropdown {
  background: #fff;
  border: 1px solid #e4e7ed;
  border-radius: 4px;
  box-shadow: 0 2px 12px 0 rgba(0, 0, 0, 0.1);
  max-height: 200px;
  overflow-y: auto;
  min-width: 200px;
}

.mention-item {
  padding: 8px 12px;
  cursor: pointer;
  transition: background-color 0.2s;
}

.mention-item:hover,
.mention-item.active {
  background-color: #f5f7fa;
}

.mention-item-content {
  display: flex;
  align-items: center;
  gap: 8px;
}

.mention-username {
  font-weight: 500;
  color: #303133;
}

.mention-student-id {
  font-size: 12px;
  color: #909399;
}
</style>
