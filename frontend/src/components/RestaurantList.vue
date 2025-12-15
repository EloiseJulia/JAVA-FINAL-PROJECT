<template>
  <div class="card">
    <div class="section-title">
      🍽️ Restaurant List
      <el-button size="small" @click="$emit('refresh')" :loading="loading">Refresh</el-button>
    </div>
    <el-table :data="restaurants" height="320" v-loading="loading" empty-text="No data">
      <el-table-column prop="id" label="ID" width="70" />
      <el-table-column prop="name" label="Name" />
      <el-table-column prop="address" label="Address" />
      <el-table-column prop="phoneNumber" label="Phone" />
      <el-table-column label="Actions" width="180">
        <template #default="scope">
          <el-button size="small" @click="$emit('view-detail', scope.row)">Details</el-button>
          <el-button type="primary" size="small" @click="$emit('book', scope.row)">Book</el-button>
        </template>
      </el-table-column>
    </el-table>
  </div>
</template>

<script setup>
defineProps({
  restaurants: {
    type: Array,
    default: () => []
  },
  loading: {
    type: Boolean,
    default: false
  }
})

defineEmits(['refresh', 'view-detail', 'book'])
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

