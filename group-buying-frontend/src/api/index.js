import axios from 'axios'
import { ElMessage } from 'element-plus'
import router from '@/router'

const api = axios.create({
  baseURL: '/api',
  timeout: 15000
})

api.interceptors.request.use(config => {
  const token = localStorage.getItem('token')
  if (token) {
    config.headers.Authorization = 'Bearer ' + token
  }
  return config
})

api.interceptors.response.use(
  response => {
    const res = response.data
    if (res.code === 200) {
      return res.data
    }
    ElMessage.error(res.message || '请求失败')
    return Promise.reject(new Error(res.message || '请求失败'))
  },
  error => {
    if (error.response?.status === 401) {
      localStorage.removeItem('token')
      localStorage.removeItem('userInfo')
      router.push('/login')
      ElMessage.error('登录已过期，请重新登录')
    } else if (error.response?.status === 403) {
      // 检测 token 中的角色是否过期（token 旧、store 新）
      const token = localStorage.getItem('token')
      const userInfo = JSON.parse(localStorage.getItem('userInfo') || 'null')
      if (token && userInfo?.roles?.length > 0) {
        try {
          const payload = JSON.parse(atob(token.split('.')[1]))
          const tokenRoles = (payload.roles || payload.role || '').split(',').filter(Boolean)
          const hasNewRole = userInfo.roles.some(r => !tokenRoles.includes(r))
          if (hasNewRole) {
            ElMessage.warning('角色信息已更新，请重新登录')
            localStorage.removeItem('token')
            localStorage.removeItem('userInfo')
            router.push('/login')
            return Promise.reject(error)
          }
        } catch {}
      }
      ElMessage.error(error.response?.data?.message || '权限不足')
    } else {
      ElMessage.error(error.response?.data?.message || '请求失败')
    }
    return Promise.reject(error)
  }
)

export default api
