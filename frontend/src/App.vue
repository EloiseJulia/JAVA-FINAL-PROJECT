<template>
  <div style="padding: 20px;">
    <h1>🥟 Dumpling House Reservation</h1>
    
    <el-table :data="restaurants" style="width: 100%; margin-top: 20px;" v-loading="loading">
      <el-table-column prop="id" label="ID" width="80" />
      <el-table-column prop="name" label="Name" />
      <el-table-column prop="address" label="Address" />
      <el-table-column prop="phoneNumber" label="Phone" />
      <el-table-column label="Actions" width="120">
        <template #default="scope">
          <el-button type="primary" size="small" @click="openReservationDialog(scope.row)">
            Reserve
          </el-button>
        </template>
      </el-table-column>
    </el-table>

    <!-- Reservation Dialog -->
    <el-dialog v-model="dialogVisible" title="Create Reservation" width="500px">
      <el-form :model="reservationForm" label-width="120px">
        <el-form-item label="Customer ID" required>
          <el-input v-model.number="reservationForm.customerId" placeholder="Enter Customer ID" />
        </el-form-item>
        <el-form-item label="Table ID" required>
          <el-input v-model.number="reservationForm.tableId" placeholder="Enter Table ID" />
        </el-form-item>
        <el-form-item label="Date" required>
          <el-date-picker
            v-model="reservationForm.date"
            type="date"
            placeholder="Select date"
            format="YYYY-MM-DD"
            value-format="YYYY-MM-DD"
            style="width: 100%"
          />
        </el-form-item>
        <el-form-item label="Time" required>
          <el-time-select
            v-model="reservationForm.time"
            placeholder="Select time"
            format="HH:mm"
            value-format="HH:mm"
            style="width: 100%"
            :picker-options="{
              start: '00:00',
              step: '00:30',
              end: '23:30'
            }"
          />
        </el-form-item>
        <el-form-item label="Num Guests" required>
          <el-input-number
            v-model="reservationForm.numGuests"
            :min="1"
            :max="20"
            placeholder="Number of guests"
            style="width: 100%"
          />
        </el-form-item>
      </el-form>
      <template #footer>
        <span class="dialog-footer">
          <el-button @click="dialogVisible = false">Cancel</el-button>
          <el-button type="primary" @click="submitReservation" :loading="submitting">
            Submit
          </el-button>
        </span>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import axios from 'axios'
import { ElMessage } from 'element-plus'

const API_BASE_URL = '/api'

const restaurants = ref([])
const loading = ref(false)
const dialogVisible = ref(false)
const submitting = ref(false)
const selectedRestaurant = ref(null)

const reservationForm = ref({
  customerId: null,
  tableId: null,
  date: '',
  time: '',
  numGuests: 1
})

const fetchRestaurants = async () => {
  loading.value = true
  try {
    const response = await axios.get(`${API_BASE_URL}/restaurants`)
    restaurants.value = response.data
  } catch (error) {
    ElMessage.error('Failed to fetch restaurants: ' + (error.response?.data?.message || error.message))
  } finally {
    loading.value = false
  }
}

const openReservationDialog = (restaurant) => {
  selectedRestaurant.value = restaurant
  reservationForm.value = {
    customerId: null,
    tableId: null,
    date: '',
    time: '',
    numGuests: 1
  }
  dialogVisible.value = true
}

const submitReservation = async () => {
  if (!reservationForm.value.customerId || !reservationForm.value.tableId || 
      !reservationForm.value.date || !reservationForm.value.time || 
      !reservationForm.value.numGuests) {
    ElMessage.warning('Please fill in all fields')
    return
  }

  submitting.value = true
  try {
    const payload = {
      customerId: reservationForm.value.customerId,
      tableId: reservationForm.value.tableId,
      date: reservationForm.value.date,
      time: reservationForm.value.time,
      numGuests: reservationForm.value.numGuests
    }
    
    await axios.post(`${API_BASE_URL}/reservations`, payload)
    ElMessage.success('Reservation created successfully!')
    dialogVisible.value = false
  } catch (error) {
    ElMessage.error('Failed to create reservation: ' + (error.response?.data?.message || error.message))
  } finally {
    submitting.value = false
  }
}

onMounted(() => {
  fetchRestaurants()
})
</script>

<style>
body { 
  margin: 0; 
  font-family: sans-serif; 
}
</style>