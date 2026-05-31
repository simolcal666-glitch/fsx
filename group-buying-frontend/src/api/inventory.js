import api from './index'
export const getInventory = params => api.get('/inventory', { params })
export const addStock = data => api.post('/inventory/add', data)
export const adjustStock = data => api.post('/inventory/adjust', data)
export const getWarningProducts = () => api.get('/inventory/warning')
