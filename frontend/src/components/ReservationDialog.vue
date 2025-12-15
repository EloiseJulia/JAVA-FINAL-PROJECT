<template>
  <el-dialog v-model="visible" title="Create Reservation" width="520px" @close="handleClose">
    <div class="muted" style="margin-bottom: 8px;">
      Restaurant: {{ selectedRestaurant?.name || '' }}
    </div>
    <el-form :model="form" label-width="110px">
      <el-form-item label="Table ID" required>
        <el-input v-model.number="form.tableId" placeholder="Table ID (view in details)" />
      </el-form-item>
      <el-form-item label="Date" required>
        <el-date-picker
          v-model="form.date"
          type="date"
          placeholder="Select Date"
          format="YYYY-MM-DD"
          value-format="YYYY-MM-DD"
          style="width: 100%"
        />
      </el-form-item>
      <el-form-item label="Time" required>
        <el-time-select
          v-model="form.time"
          placeholder="Select Time"
          format="HH:mm"
          value-format="HH:mm"
          style="width: 100%"
          :picker-options="{
            start: '10:00',
            step: '00:30',
            end: '22:00'
          }"
        />
      </el-form-item>
      <el-form-item label="Guests" required>
        <el-input-number
          v-model="form.numGuests"
          :min="1"
          :max="20"
          style="width: 100%"
        />
      </el-form-item>
    </el-form>
    <template #footer>
      <el-button @click="handleClose">Cancel</el-button>
      <el-button type="primary" :loading="submitting" @click="handleSubmit">
        Submit
      </el-button>
    </template>
  </el-dialog>
</template>

<script setup>
import { ref, watch } from 'vue'

const props = defineProps({
  modelValue: {
    type: Boolean,
    default: false
  },
  selectedRestaurant: {
    type: Object,
    default: null
  },
  submitting: {
    type: Boolean,
    default: false
  }
})

const emit = defineEmits(['update:modelValue', 'submit', 'close'])

const visible = ref(props.modelValue)
const form = ref({
  tableId: null,
  date: '',
  time: '',
  numGuests: 2
})

watch(() => props.modelValue, (val) => {
  visible.value = val
  if (val) {
    form.value = {
      tableId: null,
      date: '',
      time: '',
      numGuests: 2
    }
  }
})

watch(visible, (val) => {
  emit('update:modelValue', val)
})

const handleSubmit = () => {
  emit('submit', form.value)
}

const handleClose = () => {
  visible.value = false
  emit('close')
}
</script>

<style scoped>
.muted {
  color: #909399;
  font-size: 14px;
}
</style>

