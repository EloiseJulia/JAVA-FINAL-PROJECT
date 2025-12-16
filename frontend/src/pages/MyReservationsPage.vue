<template>
  <div>
    <h3>My Reservations</h3>
    <el-alert
      v-if="!customerId"
      type="info"
      :closable="false"
      show-icon
      title="Please login first to view your reservations."
      style="margin-bottom: 12px"
    />
    <el-skeleton v-if="loading" rows="4" animated />
    <el-table v-else-if="reservations.length" :data="reservations" style="width: 100%">
      <el-table-column prop="id" label="ID" />
      <el-table-column prop="reservationTime" label="Start Time" />
      <el-table-column prop="endTime" label="End Time" />
      <el-table-column prop="numGuests" label="Guests" />
      <el-table-column prop="status" label="Status" />
      <el-table-column label="Actions" width="160">
        <template #default="{ row }">
          <el-button
            v-if="row.status === 'PENDING' || row.status === 'CONFIRMED'"
            size="small"
            type="danger"
            @click="cancel(row)"
          >
            Cancel
          </el-button>
        </template>
      </el-table-column>
    </el-table>
    <div v-else-if="customerId && !loading">You have no reservations yet.</div>
    <el-alert
      v-if="error"
      type="error"
      :closable="false"
      show-icon
      :title="error"
      style="margin-top: 8px"
    />
  </div>
</template>

<script setup>
import { onMounted, ref } from 'vue';
import { ElMessageBox, ElMessage } from 'element-plus';
import { cancelReservation, fetchMyReservations } from '../services/api';

const reservations = ref([]);
const loading = ref(false);
const error = ref('');
const customerId = Number(localStorage.getItem('customerId') || 0);

async function loadReservations() {
  if (!customerId) return;
  loading.value = true;
  error.value = '';
  try {
    reservations.value = await fetchMyReservations(customerId);
  } catch (e) {
    const msg = e?.response?.data?.message || 'Failed to load reservations';
    error.value = msg;
  } finally {
    loading.value = false;
  }
}

async function cancel(row) {
  try {
    await ElMessageBox.confirm(
      `Cancel reservation #${row.id}?`,
      'Confirm',
      { type: 'warning' }
    );
  } catch {
    return;
  }

  try {
    await cancelReservation(row.id);
    ElMessage.success('Reservation cancelled');
    await loadReservations();
  } catch (e) {
    const msg = e?.response?.data?.message || 'Failed to cancel reservation';
    ElMessage.error(msg);
  }
}

onMounted(loadReservations);
</script>


