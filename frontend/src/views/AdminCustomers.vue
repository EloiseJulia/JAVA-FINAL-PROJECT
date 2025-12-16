<template>
  <div>
    <div class="card" style="margin-bottom: 20px;">
      <div class="section-title">
        👥 Customer Management
        <el-button type="primary" @click="dialogVisible = true">Create Customer</el-button>
      </div>
    </div>

    <!-- Search Customer by ID -->
    <div class="card">
      <div class="section-title">Search Customer by ID</div>
      <div style="display: flex; gap: 12px; align-items: center; margin-bottom: 16px;">
        <el-input
          v-model="searchCustomerId"
          placeholder="Enter Customer ID"
          style="width: 200px;"
          @keyup.enter="searchCustomer"
        />
        <el-button type="primary" @click="searchCustomer" :loading="searching">Search</el-button>
      </div>
      <p class="muted">Note: Backend doesn't provide a list endpoint. Search by ID to view customer details.</p>
    </div>

    <!-- Customer Details Dialog -->
    <el-dialog v-model="detailDialogVisible" title="Customer Details" width="600px">
      <div v-if="selectedCustomer">
        <el-descriptions :column="2" border>
          <el-descriptions-item label="ID">{{ selectedCustomer.id }}</el-descriptions-item>
          <el-descriptions-item label="Email">{{ selectedCustomer.email }}</el-descriptions-item>
          <el-descriptions-item label="First Name">{{ selectedCustomer.firstName }}</el-descriptions-item>
          <el-descriptions-item label="Last Name">{{ selectedCustomer.lastName }}</el-descriptions-item>
          <el-descriptions-item label="Phone">{{ selectedCustomer.phoneNumber }}</el-descriptions-item>
        </el-descriptions>
        <div style="margin-top: 20px; text-align: right;">
          <el-button type="primary" @click="viewReservations(selectedCustomer.id)">View Reservations</el-button>
        </div>
      </div>
    </el-dialog>

    <!-- Customer Reservations Dialog -->
    <el-dialog v-model="reservationsDialogVisible" title="Customer Reservations" width="900px">
      <el-table :data="customerReservations" v-loading="reservationsLoading" empty-text="No reservations">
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
      </el-table>
    </el-dialog>

    <!-- Create Customer Dialog -->
    <el-dialog v-model="dialogVisible" title="Create Customer" width="500px">
      <el-form :model="customerForm" label-width="120px">
        <el-form-item label="First Name" required>
          <el-input v-model="customerForm.firstName" />
        </el-form-item>
        <el-form-item label="Last Name" required>
          <el-input v-model="customerForm.lastName" />
        </el-form-item>
        <el-form-item label="Email" required>
          <el-input v-model="customerForm.email" type="email" />
        </el-form-item>
        <el-form-item label="Phone Number" required>
          <el-input v-model="customerForm.phoneNumber" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">Cancel</el-button>
        <el-button type="primary" :loading="creating" @click="handleCreateCustomer">Create</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { customerApi } from '../api/customer'
import { ElMessage } from 'element-plus'

const searchCustomerId = ref('')
const searching = ref(false)
const dialogVisible = ref(false)
const detailDialogVisible = ref(false)
const reservationsDialogVisible = ref(false)
const selectedCustomer = ref(null)
const customerReservations = ref([])
const reservationsLoading = ref(false)
const creating = ref(false)

const customerForm = ref({
  firstName: '',
  lastName: '',
  email: '',
  phoneNumber: ''
})

const searchCustomer = async () => {
  if (!searchCustomerId.value) {
    ElMessage.warning('Please enter a customer ID')
    return
  }
  
  searching.value = true
  try {
    const { data } = await customerApi.getById(parseInt(searchCustomerId.value))
    selectedCustomer.value = data
    detailDialogVisible.value = true
    ElMessage.success('Customer found')
  } catch (error) {
    ElMessage.error('Failed to load customer: ' + (error.response?.data?.message || error.message))
    selectedCustomer.value = null
  } finally {
    searching.value = false
  }
}

const viewReservations = async (customerId) => {
  reservationsDialogVisible.value = true
  reservationsLoading.value = true
  try {
    const id = typeof customerId === 'object' ? customerId.id : customerId
    const { data } = await customerApi.getReservations(id)
    customerReservations.value = data
  } catch (error) {
    ElMessage.error('Failed to load reservations: ' + (error.response?.data?.message || error.message))
  } finally {
    reservationsLoading.value = false
  }
}

const handleCreateCustomer = async () => {
  if (!customerForm.value.firstName || !customerForm.value.lastName || !customerForm.value.email || !customerForm.value.phoneNumber) {
    ElMessage.warning('Please fill in all fields')
    return
  }
  
  creating.value = true
  try {
    const { data } = await customerApi.create(customerForm.value)
    ElMessage.success('Customer created successfully')
    dialogVisible.value = false
    customerForm.value = { firstName: '', lastName: '', email: '', phoneNumber: '' }
    // Optionally search for the newly created customer
    searchCustomerId.value = data.id.toString()
    await searchCustomer()
  } catch (error) {
    ElMessage.error('Failed to create customer: ' + (error.response?.data?.message || error.message))
  } finally {
    creating.value = false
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

// No need to load on mount since we search by ID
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

