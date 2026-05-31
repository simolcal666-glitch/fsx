import api from './index'
export const getProducts = params => api.get('/product/list', { params })
export const getProductDetail = id => api.get('/product/' + id)
export const getCategories = () => api.get('/category/list')
export const getCategoryProducts = (id, params) => api.get('/product/list', { params: { ...params, categoryId: id } })
export const createProduct = data => api.post('/product', data)
export const updateProduct = (id, data) => api.put('/product/' + id, data)
export const deleteProduct = id => api.delete('/product/' + id)
