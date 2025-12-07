<template>
  <div class="container py-5">
    <div class="row justify-content-center align-items-center" style="min-height: 60vh;">
      <div class="col-md-5 col-lg-4">
        
        <div class="text-center mb-5">
           <h2 class="fw-bold mb-0">Reserve<span class="text-success">Eats</span></h2>
           <p class="text-muted">Welcome back</p>
        </div>

        <form @submit.prevent="handleLogin">
          <div class="mb-3">
            <input v-model="email" type="email" class="form-control form-control-lg" required placeholder="Enter your email">
          </div>
          <div class="mb-4">
            <input v-model="password" type="password" class="form-control form-control-lg" required placeholder="Enter your password">
          </div>
          <div class="d-grid gap-3">
            <button type="submit" class="btn btn-primary btn-lg w-100">Continue</button>
            <button type="button" class="btn btn-light btn-lg w-100" @click="router.push('/')">Cancel</button>
          </div>
          
          <div class="text-center mt-4">
            <a href="#" class="text-muted small text-decoration-none">New here? Create an account</a>
          </div>
        </form>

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
