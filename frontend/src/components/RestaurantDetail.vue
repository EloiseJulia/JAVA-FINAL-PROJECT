<template>
  <div class="card" v-if="props.restaurantDetail">
    <div class="section-title">🏠 Restaurant Details</div>
    <p>{{ props.restaurantDetail.name }} ｜ {{ props.restaurantDetail.address }} ｜ {{ props.restaurantDetail.phoneNumber }}</p>
    <div style="margin-bottom: 12px;">
      <el-date-picker
        v-model="props.availabilityQuery.date"
        type="date"
        placeholder="Select Date"
        format="YYYY-MM-DD"
        value-format="YYYY-MM-DD"
        style="width: 160px; margin-right: 8px;"
      />
      <el-time-select
        v-model="props.availabilityQuery.time"
        placeholder="Select Time"
        format="HH:mm"
        value-format="HH:mm"
        style="width: 140px; margin-right: 8px;"
        :picker-options="{
          start: '10:00',
          step: '00:30',
          end: '22:00'
        }"
      />
      <el-button type="primary" size="small" @click="handleCheckAvailability" :disabled="!props.availabilityQuery?.date || !props.availabilityQuery?.time">
        Check Availability
      </el-button>
    </div>
    <el-table :data="props.restaurantDetail?.tables || []" size="small" empty-text="No table information" :key="tableKey">
      <el-table-column prop="id" label="Table ID" width="100" />
      <el-table-column prop="tableNumber" label="Number" width="120" />
      <el-table-column prop="capacity" label="Capacity" width="100" />
      <el-table-column label="Availability" width="120">
        <template #default="scope">
          <el-tag 
            v-if="props.availabilityQuery?.date && props.availabilityQuery?.time && scope.row.available !== undefined"
            :type="scope.row.available ? 'success' : 'danger'" 
            size="small"
          >
            {{ scope.row.available ? 'Available' : 'Unavailable' }}
          </el-tag>
          <span v-else style="color: #909399; font-size: 12px;">Please select date and time to query</span>
        </template>
      </el-table-column>
    </el-table>
  </div>
</template>

<script setup>
import { watch, computed, ref } from 'vue'

const props = defineProps({
  restaurantDetail: {
    type: Object,
    default: null
  },
  availabilityQuery: {
    type: Object,
    required: true
  }
})

const emit = defineEmits(['update:restaurantDetail', 'check-availability', 'clear-availability'])

// Use a key to force table re-render when data changes
const tableKey = ref(0)
const lastRestaurantId = ref(null)

// Reset availability query when restaurant changes (only when restaurant ID changes)
watch(() => props.restaurantDetail?.id, (newId) => {
  if (newId && newId !== lastRestaurantId.value) {
    lastRestaurantId.value = newId
    if (props.availabilityQuery) {
      props.availabilityQuery.date = ''
      props.availabilityQuery.time = ''
    }
    tableKey.value++
  }
}, { immediate: false })

const handleCheckAvailability = () => {
  emit('check-availability')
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
</style>

