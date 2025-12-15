<template>
  <div>
    <ReservationList
      :reservations="myReservations"
      :loading="myLoading"
      :customer-id="authStore.customerId"
      @refresh="handleRefresh"
      @cancel="handleCancel"
    />
  </div>
</template>

<script setup>
import { onMounted } from 'vue'
import { useAuthStore } from '../stores/auth'
import { useReservation } from '../composables/useReservation'
import ReservationList from '../components/ReservationList.vue'

const authStore = useAuthStore()
const { myReservations, myLoading, loadMyReservations, cancelReservation } = useReservation()

onMounted(() => {
  if (authStore.customerId) {
    loadMyReservations(authStore.customerId)
  }
})

const handleRefresh = () => {
  loadMyReservations(authStore.customerId)
}

const handleCancel = async (id) => {
  await cancelReservation(id, authStore.customerId)
}
</script>

