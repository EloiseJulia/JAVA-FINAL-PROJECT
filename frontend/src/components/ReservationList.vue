<template>
  <div class="card" v-if="customerId">
    <div class="section-title">
      📜 My Reservations
      <el-button size="small" @click="$emit('refresh')" :loading="loading">Refresh</el-button>
    </div>
    <el-table :data="reservations" empty-text="No reservations" size="small" v-loading="loading">
      <el-table-column prop="id" label="ID" width="70" />
      <el-table-column prop="restaurantName" label="Restaurant" />
      <el-table-column prop="tableId" label="Table ID" width="90" />
      <el-table-column prop="date" label="Date" width="110" />
      <el-table-column prop="time" label="Time" width="90" />
      <el-table-column prop="numGuests" label="Guests" width="80" />
      <el-table-column prop="status" label="Status" width="110" />
      <el-table-column label="Actions" width="120">
        <template #default="scope">
          <el-button
            size="small"
            type="danger"
            @click="$emit('cancel', scope.row.id)"
            :disabled="scope.row.status !== 'PENDING' && scope.row.status !== 'CONFIRMED'"
          >
            Cancel
          </el-button>
        </template>
      </el-table-column>
    </el-table>
  </div>
</template>

<script setup>
defineProps({
  reservations: {
    type: Array,
    default: () => []
  },
  loading: {
    type: Boolean,
    default: false
  },
  customerId: {
    type: [Number, String],
    default: null
  }
})

defineEmits(['refresh', 'cancel'])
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
</style>

