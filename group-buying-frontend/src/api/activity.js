import api from './index'
export const getActivities = params => api.get('/activity/list', { params })
export const getActivityDetail = id => api.get('/activity/' + id)
export const getActiveActivities = () => api.get('/activity/active')
export const getActivityProducts = id => api.get('/activity/' + id + '/products')
export const createActivity = data => api.post('/activity/create', data)
export const updateActivity = (id, data) => api.put('/activity/' + id, data)
export const endActivity = id => api.put('/activity/' + id + '/end')
export const addProductToActivity = (id, data) => api.post('/activity/' + id + '/products', data)
