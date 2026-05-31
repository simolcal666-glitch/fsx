import api from './index'
export const getSummary = () => api.get('/commission/summary')
export const getCommissions = params => api.get('/commission/list', { params })
export const withdraw = data => api.post('/commission/withdraw', data)
