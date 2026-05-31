import api from './index'
export const getDashboard = () => api.get('/statistics/dashboard')
export const getSalesStats = params => api.get('/statistics/sales', { params })
export const getTopProducts = params => api.get('/statistics/products/top', { params })
export const getLeaderRanking = params => api.get('/statistics/leaders/ranking', { params })
export const getSalesTrend = params => api.get('/statistics/sales/trend', { params })
export const getUserGrowth = params => api.get('/statistics/users/growth', { params })
export const getCommunityStats = () => api.get('/statistics/community')
export const getCommissionStats = () => api.get('/statistics/commission')
