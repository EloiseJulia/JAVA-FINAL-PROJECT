import { defineStore } from 'pinia'
import { authApi } from '@/api/auth'

export const useAuthStore = defineStore('auth', {
  state: () => ({
    token: localStorage.getItem('token') || null,
    user: null
  }),

  getters: {
    isAuthenticated: (state) => !!state.token,
    isAdmin: (state) => state.user?.roles?.includes('ROLE_ADMIN') || false
  },

  actions: {
    async login(credentials) {
      const response = await authApi.login(credentials)
      this.token = response.token
      this.user = {
        id: response.id,
        username: response.username,
        email: response.email,
        roles: response.roles
      }
      localStorage.setItem('token', response.token)
    },

    async register(userData) {
      await authApi.register(userData)
    },

    async loadUser() {
      if (!this.token) return
      try {
        const user = await authApi.getCurrentUser()
        this.user = user
      } catch (error) {
        this.logout()
      }
    },

    logout() {
      this.token = null
      this.user = null
      localStorage.removeItem('token')
    }
  }
})
