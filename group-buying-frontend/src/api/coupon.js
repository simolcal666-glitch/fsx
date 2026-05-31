import api from './index'

// 用户端
export const getAvailableCoupons = params => api.get('/coupon/available', { params })
export const claimCoupon = id => api.post('/coupon/' + id + '/claim')
export const getMyCoupons = params => api.get('/coupon/my', { params })
export const getBestCoupon = params => api.get('/coupon/best', { params })

// 管理端
export const getAdminCoupons = params => api.get('/coupon/admin/list', { params })
export const createCoupon = data => api.post('/coupon/admin/create', data)
export const updateCoupon = (id, data) => api.put('/coupon/admin/' + id, data)
export const deleteCoupon = id => api.delete('/coupon/admin/' + id)
