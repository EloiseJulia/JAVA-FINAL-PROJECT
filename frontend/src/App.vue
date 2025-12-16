<template>
  <el-container style="min-height: 100vh">
    <el-header>
      <el-row align="middle" justify="space-between">
        <el-col :span="12">
          <h2 style="color: white; margin: 0">Restaurant Reservation Demo</h2>
        </el-col>
        <el-col :span="12" style="text-align: right">
          <el-space>
            <el-button type="text" @click="$router.push('/restaurants')">Restaurants</el-button>
            <el-button type="text" @click="$router.push('/my-reservations')">My Reservations</el-button>
            <el-button v-if="!isLoggedIn" type="primary" @click="$router.push('/login')">Login</el-button>
            <el-dropdown v-else>
              <span class="el-dropdown-link" style="color: white; cursor: pointer">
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
  font-family: system-ui, -apple-system, BlinkMacSystemFont, 'Segoe UI', sans-serif;
}
.el-header {
  background-color: #409eff;
}
</style>


