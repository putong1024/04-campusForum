import request from '@/utils/request'

// 管理员API
export const adminApi = {
  login: (data) => request.post('/admin/login', data),
  list: (params) => request.get('/admin/list', { params }),
  add: (data) => request.post('/admin/add', data),
  update: (data) => request.put('/admin/update', data),
  delete: (id) => request.delete(`/admin/delete/${id}`),
  getStatistics: () => request.get('/admin/statistics')
}

// 用户API
export const userApi = {
  login: (data) => request.post('/user/login', data),
  register: (data) => request.post('/user/register', data),
  getInfo: () => request.get('/user/info'),
  update: (data) => request.put('/user/update', data),
  list: (params) => request.get('/user/list', { params }),
  mute: (data) => request.post('/user/mute', data),
  ban: (id) => request.post(`/user/ban/${id}`),
  unban: (id) => request.post(`/user/unban/${id}`),
  unmute: (id) => request.post(`/user/unmute/${id}`)
}

// 板块API
export const sectionApi = {
  getEnabled: () => request.get('/section/enabled'),
  list: (params) => request.get('/section/list', { params }),
  add: (data) => request.post('/section/add', data),
  update: (data) => request.put('/section/update', data),
  delete: (id) => request.delete(`/section/delete/${id}`)
}

// 帖子API
export const postApi = {
  publish: (data) => request.post('/post/publish', data),
  page: (params) => request.get('/post/page', { params }),
  getById: (id) => request.get(`/post/${id}`),
  list: (params) => request.get('/post/list', { params }),
  audit: (data) => request.post('/post/audit', data),
  updateStatus: (data) => request.put('/post/status', data),
  getMyPosts: (params) => request.get('/post/my-posts', { params }),
  getParticipatedPosts: (params) => request.get('/post/participated-posts', { params }),
  update: (data) => request.put('/post/update', data),
  hide: (id) => request.put(`/post/hide/${id}`),
  show: (id) => request.put(`/post/show/${id}`),
  delete: (id) => request.delete(`/post/${id}`)
}

// 评论API
export const commentApi = {
  add: (data) => request.post('/comment/add', data),
  page: (params) => request.get('/comment/page', { params }),
  pageByRelated: (params) => request.get('/comment/page-by-related', { params }),
  list: (params) => request.get('/comment/list', { params }),
  delete: (id) => request.delete(`/comment/delete/${id}`)
}

// 失物招领API
export const lostFoundApi = {
  publish: (data) => request.post('/lost-found/publish', data),
  getLostPage: (params) => request.get('/lost-found/lost/page', { params }),
  getFoundPage: (params) => request.get('/lost-found/found/page', { params }),
  getById: (id) => request.get(`/lost-found/${id}`),
  update: (data) => request.put('/lost-found/update', data),
  markAsFound: (id) => request.put(`/lost-found/found/${id}`),
  hide: (id) => request.put(`/lost-found/hide/${id}`),
  show: (id) => request.put(`/lost-found/show/${id}`),
  delete: (id) => request.delete(`/lost-found/${id}`),
  list: (params) => request.get('/lost-found/list', { params })
}

// 跳蚤市场API
export const fleaMarketApi = {
  publish: (data) => request.post('/flea-market/publish', data),
  page: (params) => request.get('/flea-market/page', { params }),
  getById: (id) => request.get(`/flea-market/${id}`),
  update: (data) => request.put('/flea-market/update', data),
  offline: (id) => request.put(`/flea-market/offline/${id}`),
  online: (id) => request.put(`/flea-market/online/${id}`),
  delete: (id) => request.delete(`/flea-market/${id}`),
  list: (params) => request.get('/flea-market/list', { params })
}

// 跑腿API
export const errandApi = {
  publish: (data) => request.post('/errand/publish', data),
  getDemandPage: (params) => request.get('/errand/demand/page', { params }),
  getServicePage: (params) => request.get('/errand/service/page', { params }),
  getById: (id) => request.get(`/errand/${id}`),
  update: (data) => request.put('/errand/update', data),
  hide: (id) => request.put(`/errand/hide/${id}`),
  show: (id) => request.put(`/errand/show/${id}`),
  delete: (id) => request.delete(`/errand/${id}`),
  list: (params) => request.get('/errand/list', { params })
}

// 组局API
export const groupActivityApi = {
  publish: (data) => request.post('/group-activity/publish', data),
  participate: (id) => request.post(`/group-activity/participate/${id}`),
  page: (params) => request.get('/group-activity/page', { params }),
  getById: (id) => request.get(`/group-activity/${id}`),
  update: (data) => request.put('/group-activity/update', data),
  delete: (id) => request.delete(`/group-activity/${id}`),
  hide: (id) => request.put(`/group-activity/hide/${id}`),
  show: (id) => request.put(`/group-activity/show/${id}`),
  list: (params) => request.get('/group-activity/list', { params })
}

// 学习服务API
export const studyServiceApi = {
  publish: (data) => request.post('/study-service/publish', data),
  update: (data) => request.put('/study-service/update', data),
  page: (params) => request.get('/study-service/page', { params }),
  getById: (id) => request.get(`/study-service/${id}`),
  list: (params) => request.get('/study-service/list', { params }),
  delete: (id) => request.delete(`/study-service/${id}`),
  hide: (id) => request.put(`/study-service/hide/${id}`),
  show: (id) => request.put(`/study-service/show/${id}`),
  download: (id) => request.post(`/study-service/download/${id}`)
}

// 校园公告API
export const campusNoticeApi = {
  getCalendar: () => request.get('/campus-notice/calendar'),
  getBus: () => request.get('/campus-notice/bus'),
  getMap: () => request.get('/campus-notice/map'),
  getNotices: (params) => request.get('/campus-notice/notices', { params }),
  getListByType: (params) => request.get('/campus-notice/list-by-type', { params }),
  getById: (id) => request.get(`/campus-notice/${id}`),
  list: (params) => request.get('/campus-notice/list', { params }),
  save: (data) => request.post('/campus-notice/save', data),
  delete: (id) => request.delete(`/campus-notice/${id}`),
  enable: (id) => request.put(`/campus-notice/enable/${id}`),
  disable: (id) => request.put(`/campus-notice/disable/${id}`)
}

// 消息API
export const messageApi = {
  send: (data) => request.post('/message/send', data),
  getMyMessages: (params) => request.get('/message/my-messages', { params }),
  getUnreadCount: () => request.get('/message/unread-count'),
  markAsRead: (id) => request.put(`/message/read/${id}`)
}

// 私聊API
export const chatApi = {
  getOrCreateSession: (data) => request.post('/chat/session', data),
  sendMessage: (data) => request.post('/chat/message', data),
  getSessions: () => request.get('/chat/sessions'),
  getMessages: (params) => request.get('/chat/messages', { params }),
  markAsRead: (sessionId) => request.put(`/chat/read/${sessionId}`),
  markAllAsRead: () => request.put('/chat/read-all'),
  getUnreadCount: () => request.get('/chat/unread-count')
}

// 文件上传API
export const fileApi = {
  uploadImage: (file) => {
    const formData = new FormData()
    formData.append('file', file)
    return request.post('/file/upload/image', formData, {
      headers: { 'Content-Type': 'multipart/form-data' }
    })
  },
  uploadFile: (file) => {
    const formData = new FormData()
    formData.append('file', file)
    return request.post('/file/upload/file', formData, {
      headers: { 'Content-Type': 'multipart/form-data' }
    })
  }
}

// 点赞收藏API
export const postLikeApi = {
  toggle: (postId) => request.post(`/post-like/toggle/${postId}`)
}

export const postFavoriteApi = {
  toggle: (postId) => request.post(`/post-favorite/toggle/${postId}`),
  getMyFavorites: (params) => request.get('/post-favorite/my-favorites', { params })
}

// 全局搜索API
export const searchApi = {
  globalSearch: (params) => request.get('/search/global', { params })
}

// 用户关注API
export const userFollowApi = {
  toggle: (followUserId) => request.post(`/user-follow/toggle/${followUserId}`),
  isFollowing: (followUserId) => request.get(`/user-follow/is-following/${followUserId}`),
  getFollowing: (params) => request.get('/user-follow/following', { params }),
  getFollowers: (params) => request.get('/user-follow/followers', { params })
}

// 用户搜索API（用于@功能）
export const userSearchApi = {
  search: (params) => request.get('/user/search', { params })
}