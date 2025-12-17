import api from './index'

// API for authentication
export const authApi = {
  // register
  register(data) {
    return api.post('/auth/register', data)
  },
  
  // login
  login(data) {
    return api.post('/auth/login', data)
  },
  
  // refresh
  refresh(data) {
    return api.post('/auth/refresh', data)
  }
}

