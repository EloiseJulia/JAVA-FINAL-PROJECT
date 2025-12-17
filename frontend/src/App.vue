<template>
  <el-container style="min-height: 100vh">
    <el-header class="app-header">
      <el-row align="middle" justify="space-between">
        <el-col :span="12">
          <h2 class="app-logo">Restaurant Reservation Demo</h2>
        </el-col>
        <el-col :span="12" style="text-align: right">
          <el-space>
            <el-button class="nav-link" type="text" @click="$router.push('/restaurants')">Restaurants</el-button>
            <el-button class="nav-link" type="text" @click="$router.push('/my-reservations')">My Reservations</el-button>
            <el-button class="nav-link" type="text" @click="$router.push('/analytics')">Analytics</el-button>
            <el-button
              v-if="!isLoggedIn"
              class="nav-login"
              type="default"
              @click="$router.push('/login')"
            >
              Login
            </el-button>
            <el-dropdown v-else>
              <span class="el-dropdown-link nav-user">
                {{ userName || 'Me' }}
              </span>
              <template #dropdown>
                <el-dropdown-menu>
                  <el-dropdown-item @click="$router.push('/my-reservations')">My Reservations</el-dropdown-item>
                  <el-dropdown-item divided @click="logout">Logout</el-dropdown-item>
                </el-dropdown-menu>
              </template>
            </el-dropdown>
          </el-space>
        </el-col>
      </el-row>
    </el-header>
    <el-main>
      <router-view @login-success="handleLoginSuccess"></router-view>
    </el-main>
  </el-container>
</template>

<script setup>
import { computed, ref, onMounted } from 'vue';
import { fetchMe } from './services/api';

const user = ref(null);

const isLoggedIn = computed(() => !!localStorage.getItem('jwt'));
const userName = computed(() => user.value?.name);

async function loadCurrentUser() {
  if (!isLoggedIn.value) return;
  try {
    user.value = await fetchMe();
    localStorage.setItem('customerId', user.value.id);
  } catch {
    // token invalid -> clear
    localStorage.removeItem('jwt');
    localStorage.removeItem('customerId');
    user.value = null;
  }
}

function handleLoginSuccess() {
  loadCurrentUser();
}

function logout() {
  localStorage.removeItem('jwt');
  localStorage.removeItem('customerId');
  user.value = null;
}

onMounted(loadCurrentUser);
</script>

<style>
body {
  margin: 0;
  font-family: 'Nunito', system-ui, -apple-system, BlinkMacSystemFont, 'Segoe UI', sans-serif;
  background-color: #020617;
  color: #f5f6f8;
}

.app-logo {
  margin: 0;
  color: #ffffff;
  font-weight: 700;
  letter-spacing: 0.4px;
  line-height: 1.2;
}

.nav-link {
  color: #ffffff !important;
  font-weight: 600;
  border-radius: 999px !important;
  padding: 8px 14px !important;
  transition: background-color 0.15s ease, transform 0.15s ease;
}

.nav-link:hover {
  background-color: rgba(255, 255, 255, 0.06) !important;
  transform: translateY(-1px);
}

.nav-login {
  color: #ff1a3d !important;
  background-color: #ffffff !important;
  border-color: #ffffff !important;
  font-weight: 700;
  box-shadow: 0 0 0 1px rgba(255, 255, 255, 0.4), 0 10px 20px rgba(0, 0, 0, 0.5);
}

.nav-login:hover {
  filter: brightness(1.05);
  transform: translateY(-1px);
}

.nav-user {
  color: #ffffff;
  cursor: pointer;
  font-weight: 600;
}

.app-header {
  position: sticky;
  top: 0;
  z-index: 50;
  background: rgba(15, 23, 42, 0.95);
  backdrop-filter: blur(10px);
  -webkit-backdrop-filter: blur(10px);
  box-shadow: 0 2px 12px rgba(0, 0, 0, 0.45);
  border-bottom: 1px solid rgba(255, 255, 255, 0.1);
  padding: 20px 32px 16px;
}

.el-main {
  background: transparent;
  padding: 32px 32px 24px;
}
</style>


