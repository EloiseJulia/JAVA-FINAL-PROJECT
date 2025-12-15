import { ref, nextTick } from 'vue'
import { ElMessage } from 'element-plus'
import { restaurantApi } from '../api/restaurant'

export function useRestaurant() {
  const restaurants = ref([])
  const restaurantDetail = ref(null)
  const loading = ref(false)
  const availabilityQuery = ref({
    date: '',
    time: ''
  })
  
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
  
  const checkAvailability = async () => {
    if (!restaurantDetail.value || !availabilityQuery.value.date || !availabilityQuery.value.time) {
      ElMessage.warning('Please select date and time')
      return
    }
    try {
      console.log('Checking availability for:', {
        restaurantId: restaurantDetail.value.id,
        date: availabilityQuery.value.date,
        time: availabilityQuery.value.time
      })
      
      // Fetch new availability
      const { data } = await restaurantApi.getAvailability(
        restaurantDetail.value.id,
        availabilityQuery.value.date,
        availabilityQuery.value.time
      )
      
      console.log('API response:', data)
      
      // API returns list of tables with availability status
      // Create a map: tableId -> available (boolean)
      const availabilityMap = new Map()
      data.forEach(table => {
        availabilityMap.set(table.id, table.available === true)
        console.log(`Table ${table.id}: available=${table.available}`)
      })
      
      // Update each table with availability status
      // Create a fresh copy of tables array to avoid reactivity issues
      const currentTables = JSON.parse(JSON.stringify(restaurantDetail.value.tables || []))
      console.log('Current tables before update:', currentTables)
      
      if (currentTables.length === 0) {
        console.warn('No tables found in restaurantDetail')
        ElMessage.error('No tables found')
        return data
      }
      
      const updatedTables = currentTables.map(currentTable => {
        const tableId = currentTable.id
        const available = availabilityMap.has(tableId) ? availabilityMap.get(tableId) : false
        console.log(`Updating table ${tableId}: available=${available}, tableNumber=${currentTable.tableNumber}, capacity=${currentTable.capacity}`)
        
        return {
          id: currentTable.id,
          tableNumber: currentTable.tableNumber,
          capacity: currentTable.capacity,
          available: available
        }
      })
      
      console.log('Updated tables:', updatedTables)
      
      // Create a completely new restaurantDetail object
      const originalDetail = restaurantDetail.value
      const newRestaurantDetail = {
        id: originalDetail.id,
        name: originalDetail.name,
        address: originalDetail.address,
        phoneNumber: originalDetail.phoneNumber,
        openTime: originalDetail.openTime,
        closeTime: originalDetail.closeTime,
        tables: updatedTables
      }
      
      console.log('New restaurantDetail (before assignment):', newRestaurantDetail)
      
      // Use Object.assign to update the ref value, maintaining reactivity
      Object.assign(restaurantDetail.value, newRestaurantDetail)
      
      console.log('restaurantDetail.value after assignment:', restaurantDetail.value)
      console.log('restaurantDetail.value.tables:', restaurantDetail.value.tables)
      
      ElMessage.success('Availability check completed')
      return data
    } catch (error) {
      console.error('Error checking availability:', error)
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

