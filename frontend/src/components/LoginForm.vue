<template>
  <div class="card">
    <div class="section-title">🔐 Login / Register</div>
    <el-radio-group v-model="authStore.authMode" size="small" style="margin-bottom: 12px;">
      <el-radio-button label="login">Login</el-radio-button>
      <el-radio-button label="register">Register</el-radio-button>
    </el-radio-group>
    <el-form :model="authStore.authForm" label-width="100px">
      <el-form-item label="Email">
        <el-input v-model="authStore.authForm.email" placeholder="Email" />
      </el-form-item>
      <el-form-item label="Password">
        <el-input v-model="authStore.authForm.password" show-password placeholder="Password" />
      </el-form-item>
      <template v-if="authStore.authMode === 'register'">
        <el-form-item label="First Name">
          <el-input v-model="authStore.authForm.firstName" />
        </el-form-item>
        <el-form-item label="Last Name">
          <el-input v-model="authStore.authForm.lastName" />
        </el-form-item>
        <el-form-item label="Phone">
          <el-input v-model="authStore.authForm.phoneNumber" />
        </el-form-item>
      </template>
    </el-form>
    <div style="display: flex; gap: 8px;">
      <el-button type="primary" :loading="authStore.authLoading" @click="handleSubmit">
        {{ authStore.authMode === 'login' ? 'Login' : 'Register' }}
      </el-button>
      <el-button @click="authStore.resetAuth">Clear</el-button>
    </div>
    <p class="muted" style="margin-top: 8px;" v-if="authStore.isAuthenticated">
      Logged in: {{ authStore.email }} (customerId={{ authStore.customerId }})
    </p>
  </div>
</template>

<script setup>
import { useAuthStore } from '../stores/auth'

const authStore = useAuthStore()

const emit = defineEmits(['success'])

const handleSubmit = async () => {
  try {
    const result = await authStore.handleAuth()
    if (result) {
      emit('success', result)
    }
  } catch (error) {
    // Error handled in store
  }
}
</script>

<style scoped>
.card {
  background: white;
  border-radius: 8px;
  padding: 20px;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.1);
}

.section-title {
  font-size: 18px;
  font-weight: 600;
  margin-bottom: 16px;
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.muted {
  color: #909399;
  font-size: 14px;
}
</style>

