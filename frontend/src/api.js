import axios from 'axios'

const api = axios.create({
  baseURL: 'http://localhost:8080/api'
})

let accessToken = null

export const setToken = (token) => {
  accessToken = token
}

export const clearToken = () => {
  accessToken = null
}

api.interceptors.request.use((config) => {
  if (accessToken) {
    config.headers.Authorization = `Bearer ${accessToken}`
  }
  return config
})

export default api

