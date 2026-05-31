import api from './index'
export const login = data => api.post('/auth/login', data)
export const register = data => api.post('/auth/register', data)
export const getUserInfo = () => api.get('/auth/info')
export const logout = () => api.post('/auth/logout')
export const changePassword = data => api.put('/auth/password', data)
export const updateUserInfo = data => api.put('/auth/info', data)
