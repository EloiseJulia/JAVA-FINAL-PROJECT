import { defineStore } from 'pinia'
import { ref, computed } from 'vue'
import { authApi } from '../api/auth'
import { setToken, clearToken } from '../api/index'
import { ElMessage } from 'element-plus'

// Auth store: manages login state, user info, and roles
export const useAuthStore = defineStore('auth', () => {
  // State: initialize from localStorage
  const token = ref(localStorage.getItem('accessToken') || '')
  const customerId = ref(parseInt(localStorage.getItem('customerId')) || null)
  const userId = ref(parseInt(localStorage.getItem('userId')) || null)
  const email = ref(localStorage.getItem('email') || '')
  const roles = ref(JSON.parse(localStorage.getItem('roles') || '[]'))
  
  const authMode = ref('login')  // 'login' or 'register'
  const authLoading = ref(false)  // Loading state for login/register
  const authForm = ref({
    email: '',
    password: '',
    firstName: '',
    lastName: '',
    phoneNumber: ''
  })
  
  // Computed: check user status and permissions
  const isAuthenticated = computed(() => !!token.value)
  const isAdmin = computed(() => roles.value.includes('ADMIN'))
  const isManager = computed(() => roles.value.includes('MANAGER'))
  const isAdminOrManager = computed(() => isAdmin.value || isManager.value)
  
  const me = computed(() => ({
    token: token.value,
    customerId: customerId.value,
    userId: userId.value,
    email: email.value
  }))
  
  // Reset login form
  const resetAuth = () => {
    authForm.value = { email: '', password: '', firstName: '', lastName: '', phoneNumber: '' }
  }
  
  // User login: call API, save token and user info to store and localStorage
  const login = async (loginData) => {
    authLoading.value = true
    try {
      const { data } = await authApi.login(loginData)
      token.value = data.accessToken
      customerId.value = data.customerId
      userId.value = data.userId
      email.value = data.email
      roles.value = Array.isArray(data.roles) ? data.roles : []
      setToken(data.accessToken)
      localStorage.setItem('customerId', data.customerId || '')
      localStorage.setItem('userId', data.userId || '')
      localStorage.setItem('email', data.email || '')
      localStorage.setItem('roles', JSON.stringify(roles.value))
      ElMessage.success('Login successful')
      return data
    } catch (error) {
      ElMessage.error(error.response?.data?.message || 'Authentication failed')
      throw error
    } finally {
      authLoading.value = false
    }
  }
  
  // User register: call API to register new user, switch to login mode after success
  const register = async (registerData) => {
    authLoading.value = true
    try {
      await authApi.register(registerData)
      ElMessage.success('Registration successful, please login')
      authMode.value = 'login'
    } catch (error) {
      ElMessage.error(error.response?.data?.message || 'Registration failed')
      throw error
    } finally {
      authLoading.value = false
    }
  }
  
  // Handle auth: decide login or register based on authMode
  const handleAuth = async () => {
    if (!authForm.value.email || !authForm.value.password) {
      ElMessage.warning('Please fill in email and password')
      return
    }
    
    if (authMode.value === 'register') {
      await register({
        email: authForm.value.email,
        password: authForm.value.password,
        firstName: authForm.value.firstName || 'User',
        lastName: authForm.value.lastName || 'Demo',
        phoneNumber: authForm.value.phoneNumber || '+1234567890'
      })
    } else {
      return await login({
        email: authForm.value.email,
        password: authForm.value.password
      })
    }
  }
  
  // Logout: clear all user info and token
  const logout = () => {
    token.value = ''
    customerId.value = null
    userId.value = null
    email.value = ''
    roles.value = []
    clearToken()
    localStorage.removeItem('customerId')
    localStorage.removeItem('userId')
    localStorage.removeItem('email')
    localStorage.removeItem('roles')
  }
  
  // Initialize auth state from localStorage (called on app start or page refresh)
  const initFromStorage = () => {
    const savedToken = localStorage.getItem('accessToken')
    if (savedToken && !token.value) {
      token.value = savedToken
      customerId.value = parseInt(localStorage.getItem('customerId')) || null
      userId.value = parseInt(localStorage.getItem('userId')) || null
      email.value = localStorage.getItem('email') || ''
      roles.value = JSON.parse(localStorage.getItem('roles') || '[]')
    }
  }
  
  return {
    token,
    customerId,
    userId,
    email,
    roles,
    authMode,
    authLoading,
    authForm,
    isAuthenticated,
    isAdmin,
    isManager,
    isAdminOrManager,
    me,
    resetAuth,
    login,
    register,
    handleAuth,
    logout,
    initFromStorage
  }
})

