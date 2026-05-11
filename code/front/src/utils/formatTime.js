/**
 * 全局时间格式化工具
 * 将ISO格式时间（如：2026-03-01T14:57:59）转换为友好的显示格式
 */

/**
 * 格式化时间为友好的显示格式
 * @param {string|Date} time - 时间字符串或Date对象
 * @returns {string} 格式化后的时间字符串
 */
export function formatTime(time) {
  if (!time) return ''
  
  // 如果是字符串，转换为Date对象
  const date = typeof time === 'string' ? new Date(time) : time
  if (isNaN(date.getTime())) return ''
  
  const now = new Date()
  const diff = now - date
  const minutes = Math.floor(diff / 60000)
  const hours = Math.floor(diff / 3600000)
  const days = Math.floor(diff / 86400000)
  
  // 小于1分钟显示"刚刚"
  if (minutes < 1) return '刚刚'
  // 小于1小时显示"X分钟前"
  if (minutes < 60) return `${minutes}分钟前`
  // 小于24小时显示"X小时前"
  if (hours < 24) return `${hours}小时前`
  // 小于7天显示"X天前"
  if (days < 7) return `${days}天前`
  // 超过7天显示具体日期时间
  return date.toLocaleString('zh-CN', {
    year: 'numeric',
    month: '2-digit',
    day: '2-digit',
    hour: '2-digit',
    minute: '2-digit'
  })
}

/**
 * 格式化时间为完整日期时间格式
 * @param {string|Date} time - 时间字符串或Date对象
 * @returns {string} 格式化后的时间字符串
 */
export function formatDateTime(time) {
  if (!time) return ''
  
  const date = typeof time === 'string' ? new Date(time) : time
  if (isNaN(date.getTime())) return ''
  
  return date.toLocaleString('zh-CN', {
    year: 'numeric',
    month: '2-digit',
    day: '2-digit',
    hour: '2-digit',
    minute: '2-digit',
    second: '2-digit'
  })
}

/**
 * 格式化时间为日期格式（不含时间）
 * @param {string|Date} time - 时间字符串或Date对象
 * @returns {string} 格式化后的日期字符串
 */
export function formatDate(time) {
  if (!time) return ''
  
  const date = typeof time === 'string' ? new Date(time) : time
  if (isNaN(date.getTime())) return ''
  
  return date.toLocaleDateString('zh-CN', {
    year: 'numeric',
    month: '2-digit',
    day: '2-digit'
  })
}
