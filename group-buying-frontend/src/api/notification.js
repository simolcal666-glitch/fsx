import api from './index'
export const getNotifications = params => api.get('/notification/list', { params })
export const getUnreadCount = () => api.get('/notification/unread-count')
export const markRead = id => api.put('/notification/' + id + '/read')
export const markAllRead = () => api.put('/notification/read-all')
