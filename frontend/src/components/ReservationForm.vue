<template>
  <el-form :model="form" label-position="top">
    <el-form-item label="Date & Time">
      <el-date-picker
        v-model="form.dateTime"
        type="datetime"
        placeholder="Select date and time"
        format="YYYY-MM-DD HH:mm"
        value-format="YYYY-MM-DDTHH:mm:ss"
      />
    </el-form-item>
    <el-form-item label="Guests">
      <el-input-number v-model="form.numGuests" :min="1" />
    </el-form-item>
    <el-form-item>
      <el-button type="primary" :loading="loading" @click="onSubmit">Check & Reserve</el-button>
    </el-form-item>
    <el-alert
      v-if="error"
      type="error"
      :closable="false"
      show-icon
      :title="error"
      style="margin-top: 8px"
    />
  </el-form>
</template>

<script setup>
import { reactive, ref } from 'vue';

const props = defineProps({
  tableId: { type: Number, required: true }
});

const emit = defineEmits(['submit']);

const form = reactive({
  dateTime: '',
  numGuests: 2
});

const loading = ref(false);
const error = ref('');

async function onSubmit() {
  if (!form.dateTime) {
    error.value = 'Please select date and time';
    return;
  }
  loading.value = true;
  error.value = '';
  try {
    emit('submit', {
      tableId: props.tableId,
      reservationTime: form.dateTime,
      numGuests: form.numGuests
    });
  } catch (e) {
    error.value = 'Failed to create reservation';
  } finally {
    loading.value = false;
  }
}
</script>


