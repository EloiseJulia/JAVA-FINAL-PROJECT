<template>
  <div class="reservation-view">
    <el-card>
      <template #header>
        <div class="header">
          <h2>我的预约</h2>
          <el-button type="primary" @click="showAddDialog">
            <el-icon><Plus /></el-icon>
            <span>新建预约</span>
          </el-button>
        </div>
      </template>
      
      <el-table :data="reservations" v-loading="loading" stripe>
        <el-table-column prop="id" label="预约ID" width="100" />
        <el-table-column prop="restaurantName" label="餐厅" />
        <el-table-column prop="reservationTime" label="预约时间" width="180" />
        <el-table-column prop="partySize" label="人数" width="80" />
        <el-table-column prop="status" label="状态" width="120">
          <template #default="{ row }">
            <el-tag :type="getStatusType(row.status)">
              {{ getStatusText(row.status) }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="200">
          <template #default="{ row }">
            <el-button size="small" type="primary" @click="viewDetails(row)">
              查看
            </el-button>
            <el-button 
              v-if="row.status === 'PENDING'" 
              size="small" 
              type="danger" 
              @click="cancelReservation(row.id)"
            >
              取消
            </el-button>
          </template>
        </el-table-column>
      </el-table>
    </el-card>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { reservationApi } from '@/api/reservation'
import { ElMessage, ElMessageBox } from 'element-plus'

const reservations = ref([])
const loading = ref(false)

const loadReservations = async () => {
  loading.value = true
  try {
    reservations.value = await reservationApi.getAll()
  } catch (error) {
    ElMessage.error('加载预约列表失败')
  } finally {
    loading.value = false
  }
}

const getStatusType = (status) => {
  const types = {
    'PENDING': 'warning',
    'CONFIRMED': 'success',
    'CANCELLED': 'info',
    'COMPLETED': ''
  }
  return types[status] || ''
}

const getStatusText = (status) => {
  const texts = {
    'PENDING': '待确认',
    'CONFIRMED': '已确认',
    'CANCELLED': '已取消',
    'COMPLETED': '已完成'
  }
  return texts[status] || status
}

const showAddDialog = () => {
  ElMessage.info('新建预约功能开发中...')
}

const viewDetails = (reservation) => {
  ElMessage.info(`查看预约：${reservation.id}`)
}

const cancelReservation = async (id) => {
  try {
    await ElMessageBox.confirm('确定要取消这个预约吗？', '提示', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    })
    await reservationApi.delete(id)
    ElMessage.success('取消成功')
    loadReservations()
  } catch (error) {
    if (error !== 'cancel') {
      ElMessage.error('取消失败')
    }
  }
}

onMounted(() => {
  loadReservations()
})
</script>

<style scoped>
.reservation-view {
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
