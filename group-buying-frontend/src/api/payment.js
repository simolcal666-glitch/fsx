import api from './index'
export const pay = data => api.post('/payment/pay', data)
export const refund = data => api.post('/payment/refund', data)
