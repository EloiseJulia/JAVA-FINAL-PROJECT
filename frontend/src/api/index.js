import axios from 'axios'

// Use environment variable for API base URL, fallback to default for development
const apiBaseURL = import.meta.env.VITE_API_BASE_URL || 'http://localhost:8080/api'

const api = axios.create({
  baseURL: apiBaseURL
})

let accessToken = null

export const setToken = (token) => {
  accessToken = token
  if (token) {
    localStorage.setItem('accessToken', token)
  } else {
    localStorage.removeItem('accessToken')
  }
}

export const clearToken = () => {
  accessToken = null
  localStorage.removeItem('accessToken')
}

// Initialize token from localStorage
const savedToken = localStorage.getItem('accessToken')
if (savedToken) {
  accessToken = savedToken
}

api.interceptors.request.use((config) => {
  const token = accessToken || localStorage.getItem('accessToken')
  if (token) {
    config.headers.Authorization = `Bearer ${token}`
  }
  return config
})

export default api

