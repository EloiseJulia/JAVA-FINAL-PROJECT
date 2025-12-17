import axios from 'axios'

// create axios instance, configure API base URL
const apiBaseURL = import.meta.env.VITE_API_BASE_URL || 'http://localhost:8080/api'

const api = axios.create({
  baseURL: apiBaseURL
})

let accessToken = null

// set token to memory variable and localStorage
export const setToken = (token) => {
  accessToken = token
  if (token) {
    localStorage.setItem('accessToken', token)
  } else {
    localStorage.removeItem('accessToken')
  }
}

// clear token when logging out
export const clearToken = () => {
  accessToken = null
  localStorage.removeItem('accessToken')
}

// restore token when starts
const savedToken = localStorage.getItem('accessToken')
if (savedToken) {
  accessToken = savedToken
}

// add JWT token to each request header
api.interceptors.request.use((config) => {
  const token = accessToken || localStorage.getItem('accessToken')
  if (token) {
    config.headers.Authorization = `Bearer ${token}`
  }
  return config
})

export default api

