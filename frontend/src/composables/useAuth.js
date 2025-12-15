import { ref } from 'vue'
import { ElMessage } from 'element-plus'
import { authApi } from '../api/auth'
import { setToken, clearToken } from '../api/index'

export function useAuth() {
  const authMode = ref('login')
  const authLoading = ref(false)
  const authForm = ref({
    email: '',
    password: '',
    firstName: '',
    lastName: '',
    phoneNumber: ''
  })
  
  const me = ref({
    token: '',
    customerId: null,
    userId: null,
    email: ''
  })
  
  const resetAuth = () => {
    authForm.value = { email: '', password: '', firstName: '', lastName: '', phoneNumber: '' }
  }
  
  const handleAuth = async () => {
    if (!authForm.value.email || !authForm.value.password) {
      ElMessage.warning('Please fill in email and password')
      return
    }
    authLoading.value = true
    try {
      if (authMode.value === 'register') {
        await authApi.register({
          email: authForm.value.email,
          password: authForm.value.password,
          firstName: authForm.value.firstName || 'User',
          lastName: authForm.value.lastName || 'Demo',
          phoneNumber: authForm.value.phoneNumber || '+1234567890'
        })
        ElMessage.success('Registration successful, please login')
        authMode.value = 'login'
      } else {
        const { data } = await authApi.login({
          email: authForm.value.email,
          password: authForm.value.password
        })
        me.value = {
          token: data.accessToken,
          customerId: data.customerId,
          userId: data.userId,
          email: data.email
        }
        setToken(data.accessToken)
        ElMessage.success('Login successful')
        return data
      }
    } catch (error) {
      ElMessage.error(error.response?.data?.message || 'Authentication failed')
      throw error
    } finally {
      authLoading.value = false
    }
  }
  
  const logout = () => {
    me.value = { token: '', customerId: null, userId: null, email: '' }
    clearToken()
  }
  
  return {
    authMode,
    authLoading,
    authForm,
    me,
    resetAuth,
    handleAuth,
    logout
  }
}

