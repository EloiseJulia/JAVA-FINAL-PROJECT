<template>
  <el-row justify="center">
    <el-col :xs="24" :sm="16" :md="8">
      <el-card>
        <h3 style="margin-bottom: 16px">Login</h3>
        <el-form :model="form" :rules="rules" ref="formRef" label-position="top">
          <el-form-item label="Email" prop="email">
            <el-input v-model="form.email" placeholder="user@example.com" />
          </el-form-item>
          <el-form-item label="Password" prop="password">
            <el-input v-model="form.password" type="password" show-password />
          </el-form-item>
          <el-form-item>
            <el-button type="primary" :loading="loading" @click="onSubmit">Login</el-button>
          </el-form-item>
          <el-alert
            v-if="error"
            type="error"
            :closable="false"
            show-icon
            :title="error"
            style="margin-top: 8px"
          />
        </el-form>
      </el-card>
    </el-col>
  </el-row>
</template>

<script setup>
import { reactive, ref } from 'vue';
import { useRouter } from 'vue-router';
import { login } from '../services/api';

const router = useRouter();
const formRef = ref();
const loading = ref(false);
const error = ref('');

const form = reactive({
  email: '',
  password: ''
});

const rules = {
  email: [
    { required: true, message: 'Email is required', trigger: 'blur' },
    { type: 'email', message: 'Invalid email', trigger: 'blur' }
  ],
  password: [{ required: true, message: 'Password is required', trigger: 'blur' }]
};

const emit = defineEmits(['login-success']);

function onSubmit() {
  formRef.value.validate(async (valid) => {
    if (!valid) return;
    loading.value = true;
    error.value = '';
    try {
      const res = await login(form.email, form.password);
      localStorage.setItem('jwt', res.token);
      localStorage.setItem('customerId', res.customerId);
      emit('login-success');
      router.push('/restaurants');
    } catch (e) {
      error.value = 'Login failed. Please check your email/password.';
    } finally {
      loading.value = false;
    }
  });
}
</script>


