import { ref } from 'vue'
import { ElMessage } from 'element-plus'
import { reservationApi } from '../api/reservation'

export function useReservation() {
  const myReservations = ref([])
  const myLoading = ref(false)
  const dialogVisible = ref(false)
  const submitting = ref(false)
  const selectedRestaurant = ref(null)
  
  const reservationForm = ref({
    tableId: null,
    date: '',
    time: '',
    numGuests: 2
  })
  
  const loadMyReservations = async (customerId) => {
    if (!customerId) return
    myLoading.value = true
    try {
      const { data } = await reservationApi.getByCustomerId(customerId)
      myReservations.value = data
      return data
    } catch (error) {
      ElMessage.error(error.response?.data?.message || 'Failed to load reservations')
      throw error
    } finally {
      myLoading.value = false
    }
  }
  
  const submitReservation = async (customerId) => {
    if (!reservationForm.value.tableId || !reservationForm.value.date || !reservationForm.value.time) {
      ElMessage.warning('Please complete the form')
      return
    }
    submitting.value = true
    try {
      await reservationApi.create({
        customerId: customerId,
        tableId: reservationForm.value.tableId,
        date: reservationForm.value.date,
        time: reservationForm.value.time,
        numGuests: reservationForm.value.numGuests
      })
      ElMessage.success('Reservation successful')
      dialogVisible.value = false
      await loadMyReservations(customerId)
    } catch (error) {
      ElMessage.error(error.response?.data?.message || 'Reservation failed')
      throw error
    } finally {
      submitting.value = false
    }
  }
  
  const cancelReservation = async (id, customerId) => {
    try {
      await reservationApi.cancel(id)
      ElMessage.success('Cancelled')
      await loadMyReservations(customerId)
    } catch (error) {
      ElMessage.error(error.response?.data?.message || 'Cancellation failed')
      throw error
    }
  }
  
  const openReservationDialog = (restaurant) => {
    selectedRestaurant.value = restaurant
    reservationForm.value = {
      tableId: null,
      date: '',
      time: '',
      numGuests: 2
    }
    dialogVisible.value = true
  }
  
  return {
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
  }
}

