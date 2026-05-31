import api from './index'
export const createReview = data => api.post('/review/create', data)
export const getProductReviews = (id, params) => api.get('/review/product/' + id, { params })
export const replyReview = (id, data) => api.post('/review/' + id + '/reply', data)
export const getPendingReviews = params => api.get('/review/pending', { params })
