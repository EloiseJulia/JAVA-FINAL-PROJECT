import axios from 'axios'

// 创建 axios 实例，配置 API 基础地址（使用环境变量或默认值）
const apiBaseURL = import.meta.env.VITE_API_BASE_URL || 'http://localhost:8080/api'

const api = axios.create({
  baseURL: apiBaseURL
})

let accessToken = null

// 设置 token 到内存变量和 localStorage
export const setToken = (token) => {
  accessToken = token
  if (token) {
    localStorage.setItem('accessToken', token)
  } else {
    localStorage.removeItem('accessToken')
  }
}

// 清除 token（退出登录时使用）
export const clearToken = () => {
  accessToken = null
  localStorage.removeItem('accessToken')
}

// 应用启动时从 localStorage 恢复 token
const savedToken = localStorage.getItem('accessToken')
if (savedToken) {
  accessToken = savedToken
}

// 请求拦截器：自动在每个请求的 Header 中添加 JWT token
api.interceptors.request.use((config) => {
  const token = accessToken || localStorage.getItem('accessToken')
  if (token) {
    config.headers.Authorization = `Bearer ${token}`
  }
  return config
})

export default api

