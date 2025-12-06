<template>
  <div class="container py-5">
    <div class="row justify-content-center">
      <div class="col-md-5">
        <div class="card shadow">
          <div class="card-body p-5">
            <h3 class="text-center mb-4 fw-bold">Admin Login</h3>
            <form @submit.prevent="handleLogin">
              <div class="mb-3">
                <label class="form-label">Email</label>
                <input v-model="email" type="email" class="form-control" required>
              </div>
              <div class="mb-4">
                <label class="form-label">Password</label>
                <input v-model="password" type="password" class="form-control" required>
              </div>
              <div class="d-grid">
                <button type="submit" class="btn btn-dark">Sign In</button>
              </div>
            </form>
          </div>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref } from 'vue';
import { useRouter } from 'vue-router';
import api from '../services/api';

const email = ref('');
const password = ref('');
const router = useRouter();

// Clear any existing token when entering the login page
// This prevents 409/403 errors caused by sending a Customer token to the login endpoint
localStorage.removeItem('userToken');
localStorage.removeItem('userRole');
localStorage.removeItem('customerId');

const handleLogin = async () => {
  try {
    const res = await api.login({ email: email.value, password: password.value });
    localStorage.setItem('userToken', res.data.token);
    localStorage.setItem('userRole', res.data.role);
    localStorage.setItem('customerId', res.data.customerId || '');

    if (res.data.role === 'ADMIN') {
      router.push('/admin');
    } else {
      router.push('/');
    }
  } catch (e) {
    alert('Login failed. Please check your credentials.');
  }
};
</script>
