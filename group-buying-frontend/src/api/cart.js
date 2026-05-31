import api from './index'
export const getCart = () => api.get('/cart/list')
export const addToCart = data => api.post('/cart/add', data)
export const updateQuantity = (id, data) => api.put('/cart/' + id + '/quantity', data)
export const removeFromCart = id => api.delete('/cart/' + id)
export const clearCart = () => api.delete('/cart/clear')
