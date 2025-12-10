<template>
  <el-container class="app-container">
    <el-header>
      <el-menu mode="horizontal" :router="true" :default-active="$route.path">
        <el-menu-item index="/">
          <el-icon><House /></el-icon>
          <span>首页</span>
        </el-menu-item>
        <el-menu-item index="/restaurants">
          <el-icon><Shop /></el-icon>
          <span>餐厅列表</span>
        </el-menu-item>
        <el-menu-item v-if="authStore.isAuthenticated" index="/reservations">
          <el-icon><Calendar /></el-icon>
          <span>我的预约</span>
        </el-menu-item>
        
        <div class="flex-grow" />
        
        <el-menu-item v-if="!authStore.isAuthenticated" index="/login">
          <el-icon><User /></el-icon>
          <span>登录</span>
        </el-menu-item>
        <el-menu-item v-if="!authStore.isAuthenticated" index="/register">
          <el-icon><UserFilled /></el-icon>
          <span>注册</span>
        </el-menu-item>
        <el-sub-menu v-if="authStore.isAuthenticated" index="user">
          <template #title>
            <el-icon><Avatar /></el-icon>
            <span>{{ authStore.user?.username }}</span>
          </template>
          <el-menu-item @click="handleLogout">
            <el-icon><SwitchButton /></el-icon>
            <span>退出登录</span>
          </el-menu-item>
        </el-sub-menu>
      </el-menu>
    </el-header>
    
    <el-main>
      <router-view />
    </el-main>
    
    <el-footer>
      <p>&copy; 2025 Restaurant Reservation System | Phase 1-7 Complete</p>
    </el-footer>
  </el-container>
</template>

<script setup>
import { onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { useAuthStore } from '@/stores/auth'
import { ElMessage } from 'element-plus'

const router = useRouter()
const authStore = useAuthStore()

onMounted(async () => {
  if (authStore.isAuthenticated) {
    await authStore.loadUser()
  }
})

const handleLogout = () => {
  authStore.logout()
  ElMessage.success('已退出登录')
  router.push('/login')
}
</script>

<style scoped>
.app-container {
  min-height: 100vh;
}

.el-header {
  padding: 0;
  background-color: #409eff;
}

.el-menu--horizontal {
  border-bottom: none;
}

.flex-grow {
  flex-grow: 1;
}

.el-main {
  background-color: #f5f5f5;
  min-height: calc(100vh - 120px);
}

.el-footer {
  text-align: center;
  line-height: 60px;
  background-color: #2c3e50;
  color: #fff;
}
</style>
