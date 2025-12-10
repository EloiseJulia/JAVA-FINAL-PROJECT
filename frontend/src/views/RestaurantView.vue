<template>
  <div class="restaurant-view">
    <el-card>
      <template #header>
        <div class="header">
          <h2>餐厅列表</h2>
          <el-button v-if="authStore.isAdmin" type="primary" @click="showAddDialog">
            <el-icon><Plus /></el-icon>
            <span>添加餐厅</span>
          </el-button>
        </div>
      </template>
      
      <el-table :data="restaurants" v-loading="loading" stripe>
        <el-table-column prop="id" label="ID" width="80" />
        <el-table-column prop="name" label="餐厅名称" />
        <el-table-column prop="address" label="地址" />
        <el-table-column prop="openingTime" label="营业时间" width="200">
          <template #default="{ row }">
            {{ row.openingTime }} - {{ row.closingTime }}
          </template>
        </el-table-column>
        <el-table-column label="操作" width="150">
          <template #default="{ row }">
            <el-button size="small" type="primary" @click="viewDetails(row)">
              查看详情
            </el-button>
          </template>
        </el-table-column>
      </el-table>
    </el-card>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { restaurantApi } from '@/api/restaurant'
import { useAuthStore } from '@/stores/auth'
import { ElMessage } from 'element-plus'

const authStore = useAuthStore()
const restaurants = ref([])
const loading = ref(false)

const loadRestaurants = async () => {
  loading.value = true
  try {
    restaurants.value = await restaurantApi.getAll()
  } catch (error) {
    ElMessage.error('加载餐厅列表失败')
  } finally {
    loading.value = false
  }
}

const showAddDialog = () => {
  ElMessage.info('添加功能开发中...')
}

const viewDetails = (restaurant) => {
  ElMessage.info(`查看餐厅：${restaurant.name}`)
}

onMounted(() => {
  loadRestaurants()
})
</script>

<style scoped>
.restaurant-view {
  padding: 20px;
}

.header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.header h2 {
  margin: 0;
}
</style>
