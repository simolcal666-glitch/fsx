import api from './index'
export const applyLeader = data => api.post('/leader/apply', data)
export const getLeaderInfo = () => api.get('/leader/status')
export const updateLeaderInfo = data => api.put('/leader/info', data)
export const getLeaderOrders = params => api.get('/orders/leader', { params })
export const getLeaderList = () => api.get('/leader/list')
