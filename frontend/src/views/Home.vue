<template>
  <div>
    <p class="muted" style="margin-bottom: 16px;">
      Please login/register to get token and customerId, then create/view/cancel reservations.
    </p>

    <RestaurantList
        :restaurants="restaurants"
        :loading="loading"
        @refresh="fetchRestaurants"
        @view-detail="handleViewDetail"
        @book="handleBook"
      />

    <RestaurantDetail 
      :restaurant-detail="restaurantDetail" 
      :availability-query="availabilityQuery"
      @update:restaurant-detail="restaurantDetail = $event"
      @check-availability="checkAvailability"
      @clear-availability="clearAvailability"
    />

    <ReservationList
      v-if="authStore.customerId"
      :reservations="myReservations"
      :loading="myLoading"
      :customer-id="authStore.customerId"
      @refresh="handleRefreshReservations"
      @cancel="handleCancelReservation"
    />

    <ReservationDialog
      v-model="dialogVisible"
      :selected-restaurant="selectedRestaurant"
      :submitting="submitting"
      @submit="handleSubmitReservation"
      @close="dialogVisible = false"
    />
  </div>
</template>

<script setup>
import { onMounted } from 'vue'
import { useAuthStore } from '../stores/auth'
import { useRestaurant } from '../composables/useRestaurant'
import { useReservation } from '../composables/useReservation'
import RestaurantList from '../components/RestaurantList.vue'
import RestaurantDetail from '../components/RestaurantDetail.vue'
import ReservationList from '../components/ReservationList.vue'
import ReservationDialog from '../components/ReservationDialog.vue'
import { ElMessage } from 'element-plus'

const authStore = useAuthStore()
const { restaurants, loading, fetchRestaurants, viewRestaurant, restaurantDetail, availabilityQuery, checkAvailability, clearAvailability } = useRestaurant()
const {
  myReservations,
  myLoading,
  dialogVisible,
  submitting,
  selectedRestaurant,
  reservationForm,
  loadMyReservations,
  submitReservation,
  cancelReservation,
  openReservationDialog
} = useReservation()

onMounted(() => {
  authStore.initFromStorage()
  fetchRestaurants()
  if (authStore.customerId) {
    loadMyReservations(authStore.customerId)
  }
})

const handleViewDetail = async (restaurant) => {
  await viewRestaurant(restaurant)
}

const handleBook = (restaurant) => {
  if (!authStore.isAuthenticated) {
    ElMessage.warning('Please login first to get token')
    return
  }
  openReservationDialog(restaurant)
}

const handleSubmitReservation = async (formData) => {
  // Update form in composable before submitting
  Object.assign(reservationForm.value, formData)
  await submitReservation(authStore.customerId)
}

const handleRefreshReservations = () => {
  loadMyReservations(authStore.customerId)
}

const handleCancelReservation = async (id) => {
  await cancelReservation(id, authStore.customerId)
  // Refresh availability if user has queried it
  if (restaurantDetail.value && availabilityQuery.value.date && availabilityQuery.value.time) {
    await checkAvailability()
  }
}
</script>

<style scoped>
.muted {
  color: #909399;
  font-size: 14px;
  margin-bottom: 16px;
}
</style>

