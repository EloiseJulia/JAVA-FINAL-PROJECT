import { ref, nextTick } from 'vue'
import { ElMessage } from 'element-plus'
import { restaurantApi } from '../api/restaurant'

// Reusable restaurant logic: get list, details, check availability
export function useRestaurant() {
  const restaurants = ref([])
  const restaurantDetail = ref(null)
  const loading = ref(false)
  const availabilityQuery = ref({
    date: '',
    time: ''
  })
  
  // Get all restaurants list
  const fetchRestaurants = async () => {
    loading.value = true
    try {
      const { data } = await restaurantApi.getAll()
      restaurants.value = data
      return data
    } catch (error) {
      ElMessage.error('Failed to fetch restaurants: ' + (error.response?.data?.message || error.message))
      throw error
    } finally {
      loading.value = false
    }
  }
  
  // View restaurant details: get restaurant info including all tables
  const viewRestaurant = async (restaurant) => {
    try {
      const { data } = await restaurantApi.getById(restaurant.id)
      restaurantDetail.value = data
      availabilityQuery.value = { date: '', time: '' }
      return data
    } catch (error) {
      ElMessage.error('Failed to fetch details: ' + (error.response?.data?.message || error.message))
      throw error
    }
  }
  
  // Clear table availability status (reset to initial state)
  const clearAvailability = () => {
    // Clear availability status from tables
    if (restaurantDetail.value?.tables) {
      const updatedDetail = { ...restaurantDetail.value }
      updatedDetail.tables = updatedDetail.tables.map(table => ({
        ...table,
        available: undefined // Clear availability status
      }))
      restaurantDetail.value = updatedDetail
    }
  }
  
  // Check table availability: query availability for date and time, update restaurant details
  const checkAvailability = async () => {
    if (!restaurantDetail.value || !availabilityQuery.value.date || !availabilityQuery.value.time) {
      ElMessage.warning('Please select date and time')
      return
    }
    try {
      const { data } = await restaurantApi.getAvailability(
        restaurantDetail.value.id,
        availabilityQuery.value.date,
        availabilityQuery.value.time
      )
      
      // Create a map: tableId -> available (boolean)
      const availabilityMap = new Map(data.map(table => [table.id, table.available === true]))
      const currentTables = restaurantDetail.value.tables || []
      
      const updatedTables = currentTables.map(currentTable => ({
        id: currentTable.id,
        tableNumber: currentTable.tableNumber,
        capacity: currentTable.capacity,
        available: availabilityMap.get(currentTable.id) ?? false
      }))
      
      // Update restaurantDetail to trigger reactivity
      restaurantDetail.value = {
        ...restaurantDetail.value,
        tables: updatedTables
      }
      
      ElMessage.success('Availability check completed')
      return data
    } catch (error) {
      ElMessage.error('Failed to check availability: ' + (error.response?.data?.message || error.message))
      throw error
    }
  }
  
  return {
    restaurants,
    restaurantDetail,
    loading,
    availabilityQuery,
    fetchRestaurants,
    viewRestaurant,
    checkAvailability,
    clearAvailability
  }
}

