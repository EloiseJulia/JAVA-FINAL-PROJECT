<template>
  <div class="home-view">
    <el-card class="welcome-card">
      <template #header>
        <h1>欢迎来到餐厅预约系统 🍽️</h1>
      </template>
      
      <el-row :gutter="20">
        <el-col :span="8">
          <el-statistic title="可用餐厅" :value="12">
            <template #prefix>
              <el-icon><Shop /></el-icon>
            </template>
          </el-statistic>
        </el-col>
        <el-col :span="8">
          <el-statistic title="今日预约" :value="48">
            <template #prefix>
              <el-icon><Calendar /></el-icon>
            </template>
          </el-statistic>
        </el-col>
        <el-col :span="8">
          <el-statistic title="在线用户" :value="128">
            <template #prefix>
              <el-icon><User /></el-icon>
            </template>
          </el-statistic>
        </el-col>
      </el-row>
      
      <el-divider />
      
      <div class="features">
        <h2>系统功能</h2>
        <el-row :gutter="20">
          <el-col :span="6">
            <el-card shadow="hover">
              <el-icon size="48" color="#409eff"><Restaurant /></el-icon>
              <h3>餐厅管理</h3>
              <p>浏览和搜索餐厅</p>
            </el-card>
          </el-col>
          <el-col :span="6">
            <el-card shadow="hover">
              <el-icon size="48" color="#67c23a"><Calendar /></el-icon>
              <h3>在线预约</h3>
              <p>快速预约座位</p>
            </el-card>
          </el-col>
          <el-col :span="6">
            <el-card shadow="hover">
              <el-icon size="48" color="#e6a23c"><Clock /></el-icon>
              <h3>实时管理</h3>
              <p>查看预约状态</p>
            </el-card>
          </el-col>
          <el-col :span="6">
            <el-card shadow="hover">
              <el-icon size="48" color="#f56c6c"><Lock /></el-icon>
              <h3>安全认证</h3>
              <p>JWT Token保护</p>
            </el-card>
          </el-col>
        </el-row>
      </div>
      
      <el-divider />
      
      <div class="actions">
        <el-button type="primary" size="large" @click="$router.push('/restaurants')">
          <el-icon><View /></el-icon>
          <span>浏览餐厅</span>
        </el-button>
        <el-button v-if="!authStore.isAuthenticated" type="success" size="large" @click="$router.push('/register')">
          <el-icon><UserFilled /></el-icon>
          <span>立即注册</span>
        </el-button>
      </div>
    </el-card>
  </div>
</template>

<script setup>
import { useAuthStore } from '@/stores/auth'

const authStore = useAuthStore()
</script>

<style scoped>
.home-view {
  padding: 20px;
}

.welcome-card {
  max-width: 1200px;
  margin: 0 auto;
}

.welcome-card h1 {
  margin: 0;
  text-align: center;
  color: #409eff;
}

.features {
  margin: 30px 0;
}

.features h2 {
  text-align: center;
  margin-bottom: 20px;
}

.features .el-card {
  text-align: center;
  padding: 20px 0;
}

.features h3 {
  margin: 15px 0 10px;
  color: #303133;
}

.features p {
  color: #909399;
  margin: 0;
}

.actions {
  text-align: center;
  margin-top: 30px;
}

.actions .el-button {
  margin: 0 10px;
}
</style>
