<template>
  <div>
    <el-table v-if="restaurants.length" :data="restaurants" style="width: 100%" @row-click="onRowClick">
      <el-table-column prop="name" label="Name" />
      <el-table-column prop="address" label="Address" />
      <el-table-column prop="city" label="City" />
      <el-table-column prop="averageRating" label="Rating" />
    </el-table>
    <div v-else-if="!loading && !error">No restaurants found.</div>
    <el-skeleton v-if="loading" rows="4" animated />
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
defineProps({
  restaurants: { type: Array, required: true },
  loading: { type: Boolean, default: false },
  error: { type: String, default: '' }
});

const emit = defineEmits(['select']);

function onRowClick(row) {
  emit('select', row);
}
</script>


