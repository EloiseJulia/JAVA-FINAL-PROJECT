<template>
  <div>
    <div class="card" style="margin-bottom: 20px;">
      <div class="section-title">
        📋 Reservation Management
      </div>
      <p class="muted">View and manage reservations. Use customer management to find reservations by customer.</p>
    </div>

    <!-- Search Reservation by ID -->
    <div class="card" style="margin-bottom: 20px;">
      <div class="section-title">Search Reservation by ID</div>
      <div style="display: flex; gap: 12px; align-items: center;">
        <el-input
          v-model="searchId"
          placeholder="Enter Reservation ID"
          style="width: 200px;"
          @keyup.enter="searchReservation"
        />
        <el-button type="primary" @click="searchReservation" :loading="searching">Search</el-button>
      </div>
    </div>

    <!-- Reservation Details -->
    <div class="card" v-if="selectedReservation">
      <div class="section-title">Reservation Details</div>
      <el-descriptions :column="2" border style="margin-bottom: 20px;">
        <el-descriptions-item label="ID">{{ selectedReservation.id }}</el-descriptions-item>
        <el-descriptions-item label="Status">
          <el-tag :type="getStatusType(selectedReservation.status)">{{ selectedReservation.status }}</el-tag>
        </el-descriptions-item>
        <el-descriptions-item label="Restaurant">{{ selectedReservation.restaurantName }}</el-descriptions-item>
        <el-descriptions-item label="Table ID">{{ selectedReservation.tableId }}</el-descriptions-item>
        <el-descriptions-item label="Date">{{ selectedReservation.date }}</el-descriptions-item>
        <el-descriptions-item label="Time">{{ selectedReservation.time }}</el-descriptions-item>
        <el-descriptions-item label="Guests">{{ selectedReservation.numGuests }}</el-descriptions-item>
        <el-descriptions-item label="Customer ID">{{ selectedReservation.customerId }}</el-descriptions-item>
      </el-descriptions>

      <div class="section-title">Actions</div>
      <div style="display: flex; gap: 12px; flex-wrap: wrap;">
        <el-button
          v-if="selectedReservation.status === 'PENDING'"
          type="success"
          @click="handleConfirm"
          :loading="actionLoading"
        >
          Confirm Reservation
        </el-button>
        <el-button
          v-if="selectedReservation.status === 'CONFIRMED'"
          type="primary"
          @click="handleComplete"
          :loading="actionLoading"
        >
          Mark as Completed
        </el-button>
        <el-button
          v-if="selectedReservation.status === 'CONFIRMED'"
          type="warning"
          @click="handleNoShow"
          :loading="actionLoading"
        >
          Mark as No Show
        </el-button>
        <el-button
          v-if="selectedReservation.status === 'PENDING' || selectedReservation.status === 'CONFIRMED'"
          type="danger"
          @click="handleCancel"
          :loading="actionLoading"
        >
          Cancel Reservation
        </el-button>
      </div>
    </div>

    <!-- View Reservations by Customer -->
    <div class="card">
      <div class="section-title">View Reservations by Customer ID</div>
      <div style="display: flex; gap: 12px; align-items: center; margin-bottom: 16px;">
        <el-input
          v-model="customerId"
          placeholder="Enter Customer ID"
          style="width: 200px;"
          @keyup.enter="loadCustomerReservations"
        />
        <el-button type="primary" @click="loadCustomerReservations" :loading="loadingReservations">Load</el-button>
      </div>
      <el-table :data="customerReservations" v-loading="loadingReservations" empty-text="No reservations">
        <el-table-column prop="id" label="ID" width="80" />
        <el-table-column prop="restaurantName" label="Restaurant" />
        <el-table-column prop="tableId" label="Table ID" width="100" />
        <el-table-column prop="date" label="Date" width="120" />
        <el-table-column prop="time" label="Time" width="100" />
        <el-table-column prop="numGuests" label="Guests" width="80" />
        <el-table-column prop="status" label="Status" width="120">
          <template #default="scope">
            <el-tag :type="getStatusType(scope.row.status)">{{ scope.row.status }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column label="Actions" width="150">
          <template #default="scope">
            <el-button size="small" @click="viewReservation(scope.row.id)">View</el-button>
          </template>
        </el-table-column>
      </el-table>
    </div>
  </div>
</template>

<script setup>
import { ref } from 'vue'
import { reservationApi } from '../api/reservation'
import { customerApi } from '../api/customer'
import { ElMessage, ElMessageBox } from 'element-plus'

const searchId = ref('')
const searching = ref(false)
const selectedReservation = ref(null)
const actionLoading = ref(false)
const customerId = ref('')
const customerReservations = ref([])
const loadingReservations = ref(false)

const searchReservation = async () => {
  if (!searchId.value) {
    ElMessage.warning('Please enter a reservation ID')
    return
  }
  
  searching.value = true
  try {
    const { data } = await reservationApi.getById(parseInt(searchId.value))
    selectedReservation.value = data
    ElMessage.success('Reservation found')
  } catch (error) {
    ElMessage.error('Failed to load reservation: ' + (error.response?.data?.message || error.message))
    selectedReservation.value = null
  } finally {
    searching.value = false
  }
}

const viewReservation = async (id) => {
  try {
    const { data } = await reservationApi.getById(id)
    selectedReservation.value = data
    searchId.value = id.toString()
    // Scroll to top
    window.scrollTo({ top: 0, behavior: 'smooth' })
  } catch (error) {
    ElMessage.error('Failed to load reservation: ' + (error.response?.data?.message || error.message))
  }
}

const loadCustomerReservations = async () => {
  if (!customerId.value) {
    ElMessage.warning('Please enter a customer ID')
    return
  }
  
  loadingReservations.value = true
  try {
    const { data } = await customerApi.getReservations(parseInt(customerId.value))
    customerReservations.value = data
    ElMessage.success(`Loaded ${data.length} reservations`)
  } catch (error) {
    ElMessage.error('Failed to load reservations: ' + (error.response?.data?.message || error.message))
    customerReservations.value = []
  } finally {
    loadingReservations.value = false
  }
}

const handleConfirm = async () => {
  try {
    await ElMessageBox.confirm('Are you sure you want to confirm this reservation?', 'Confirm Reservation', {
      confirmButtonText: 'Confirm',
      cancelButtonText: 'Cancel',
      type: 'warning'
    })
    
    actionLoading.value = true
    const { data } = await reservationApi.confirm(selectedReservation.value.id)
    selectedReservation.value = data
    ElMessage.success('Reservation confirmed')
    // Refresh customer reservations list if loaded
    if (customerId.value) {
      await loadCustomerReservations()
    }
  } catch (error) {
    if (error !== 'cancel') {
      ElMessage.error('Failed to confirm reservation: ' + (error.response?.data?.message || error.message))
    }
  } finally {
    actionLoading.value = false
  }
}

const handleComplete = async () => {
  try {
    await ElMessageBox.confirm('Mark this reservation as completed?', 'Complete Reservation', {
      confirmButtonText: 'Complete',
      cancelButtonText: 'Cancel',
      type: 'info'
    })
    
    actionLoading.value = true
    const { data } = await reservationApi.complete(selectedReservation.value.id)
    selectedReservation.value = data
    ElMessage.success('Reservation marked as completed')
    if (customerId.value) {
      await loadCustomerReservations()
    }
  } catch (error) {
    if (error !== 'cancel') {
      ElMessage.error('Failed to complete reservation: ' + (error.response?.data?.message || error.message))
    }
  } finally {
    actionLoading.value = false
  }
}

const handleNoShow = async () => {
  try {
    await ElMessageBox.confirm('Mark this reservation as no-show?', 'No Show', {
      confirmButtonText: 'Mark No Show',
      cancelButtonText: 'Cancel',
      type: 'warning'
    })
    
    actionLoading.value = true
    const { data } = await reservationApi.markNoShow(selectedReservation.value.id)
    selectedReservation.value = data
    ElMessage.success('Reservation marked as no-show')
    if (customerId.value) {
      await loadCustomerReservations()
    }
  } catch (error) {
    if (error !== 'cancel') {
      ElMessage.error('Failed to mark no-show: ' + (error.response?.data?.message || error.message))
    }
  } finally {
    actionLoading.value = false
  }
}

const handleCancel = async () => {
  try {
    await ElMessageBox.confirm('Are you sure you want to cancel this reservation?', 'Cancel Reservation', {
      confirmButtonText: 'Cancel Reservation',
      cancelButtonText: 'No',
      type: 'warning'
    })
    
    actionLoading.value = true
    const { data } = await reservationApi.cancel(selectedReservation.value.id)
    selectedReservation.value = data
    ElMessage.success('Reservation cancelled')
    if (customerId.value) {
      await loadCustomerReservations()
    }
  } catch (error) {
    if (error !== 'cancel') {
      ElMessage.error('Failed to cancel reservation: ' + (error.response?.data?.message || error.message))
    }
  } finally {
    actionLoading.value = false
  }
}

const getStatusType = (status) => {
  const statusMap = {
    'PENDING': 'warning',
    'CONFIRMED': 'success',
    'COMPLETED': 'info',
    'CANCELLED': 'danger',
    'NO_SHOW': 'danger'
  }
  return statusMap[status] || 'info'
}
</script>

<style scoped>
.card {
  background: white;
  border-radius: 8px;
  padding: 20px;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.1);
}

.section-title {
  font-size: 18px;
  font-weight: 600;
  margin-bottom: 16px;
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.muted {
  color: #909399;
  font-size: 14px;
  margin-top: 8px;
}
</style>

