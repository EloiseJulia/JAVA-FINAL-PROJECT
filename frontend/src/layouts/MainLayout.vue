<template>
  <div class="layout">
    <header class="header">
      <h1>🥟 Dumpling House Reservation</h1>
      <nav v-if="me.token" class="nav">
        <router-link to="/">Home</router-link>
        <router-link to="/reservations">My Reservations</router-link>
        <el-divider direction="vertical" v-if="authStore.isAdminOrManager" />
        <template v-if="authStore.isAdminOrManager">
          <router-link to="/admin/reservations">{{ authStore.isAdmin ? 'Admin' : 'Manager' }}: Reservations</router-link>
          <router-link v-if="authStore.isAdmin" to="/admin/customers">Admin: Customers</router-link>
        </template>
        <el-button size="small" @click="handleLogout">Logout</el-button>
      </nav>
    </header>
    <main class="main">
      <router-view />
    </main>
  </div>
</template>

<script setup>
import { computed } from 'vue'
import { useAuthStore } from '../stores/auth'
import { useRouter } from 'vue-router'

const authStore = useAuthStore()
const router = useRouter()

const me = computed(() => authStore.me)

const handleLogout = () => {
  authStore.logout()
  router.push('/login')
}
</script>

<style scoped>
.layout {
  min-height: 100vh;
  background: #f5f5f5;
}

.header {
  background: white;
  padding: 16px 24px;
  box-shadow: 0 2px 4px rgba(0, 0, 0, 0.1);
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.header h1 {
  margin: 0;
  font-size: 20px;
}

.nav {
  display: flex;
  gap: 16px;
  align-items: center;
}

.nav a {
  color: #409eff;
  text-decoration: none;
  font-weight: 500;
}

.nav a.router-link-active {
  color: #303133;
}

.main {
  padding: 24px;
  max-width: 1400px;
  margin: 0 auto;
}
</style>

