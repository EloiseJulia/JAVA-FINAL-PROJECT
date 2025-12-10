import axios from './axios'

export const authApi = {
  login(credentials) {
    return axios.post('/auth/login', credentials)
  },
  
  register(userData) {
    return axios.post('/auth/register', userData)
  },
  
  getCurrentUser() {
    return axios.get('/auth/me')
  }
}
