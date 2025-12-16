<template>
  <el-row :gutter="16">
    <el-col :xs="24" :md="14">
      <h3>Restaurants</h3>
      <RestaurantList
        :restaurants="restaurants"
        :loading="loading"
        :error="error"
        @select="handleSelectRestaurant"
      />
    </el-col>
    <el-col :xs="24" :md="10" v-if="selectedRestaurant">
      <el-card>
        <h3>{{ selectedRestaurant.name }}</h3>
        <p>{{ selectedRestaurant.address }} ({{ selectedRestaurant.city }})</p>
        <p>Open: {{ selectedRestaurant.openTime }} - {{ selectedRestaurant.closeTime }}</p>
        <h4 style="margin-top: 12px">Tables</h4>
        <el-table :data="selectedRestaurant.tables" size="small" @row-click="onSelectTable">
          <el-table-column prop="tableNumber" label="Table" />
          <el-table-column prop="capacity" label="Capacity" />
        </el-table>
        <div v-if="selectedTable" style="margin-top: 16px">
          <h4>Make a Reservation on Table {{ selectedTable.tableNumber }}</h4>
          <ReservationForm :table-id="selectedTable.id" @submit="createReservationForTable" />
        </div>
      </el-card>
    </el-col>
  </el-row>
</template>

<script setup>
import { onMounted, ref } from 'vue';
import { ElMessage } from 'element-plus';
import RestaurantList from '../components/RestaurantList.vue';
import ReservationForm from '../components/ReservationForm.vue';
import { createReservation, fetchRestaurantDetails, fetchRestaurants } from '../services/api';

const restaurants = ref([]);
const loading = ref(false);
const error = ref('');
const selectedRestaurant = ref(null);
const selectedTable = ref(null);

async function loadRestaurants() {
  loading.value = true;
  error.value = '';
  try {
    restaurants.value = await fetchRestaurants();
  } catch (e) {
    error.value = 'Failed to load restaurants. Is the backend running on http://localhost:8080?';
  } finally {
    loading.value = false;
  }
}

async function handleSelectRestaurant(row) {
  try {
    selectedTable.value = null;
    selectedRestaurant.value = await fetchRestaurantDetails(row.id);
  } catch {
    ElMessage.error('Failed to load restaurant details');
  }
}

function onSelectTable(row) {
  selectedTable.value = row;
}

async function createReservationForTable(payload) {
  const customerId = Number(localStorage.getItem('customerId'));
  if (!customerId) {
    ElMessage.error('Please login first.');
    return;
  }
  try {
    await createReservation({
      customerId,
      tableId: payload.tableId,
      reservationTime: payload.reservationTime,
      numGuests: payload.numGuests
    });
    ElMessage.success('Reservation created successfully');
  } catch (e) {
    const msg = e?.response?.data?.message || 'Failed to create reservation';
    ElMessage.error(msg);
  }
}

onMounted(loadRestaurants);
</script>


