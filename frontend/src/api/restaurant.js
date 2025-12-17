import api from './index'

// API for restaurant
export const restaurantApi = {
  // getAll
  getAll() {
    return api.get('/restaurants')
  },
  
  // getById
  getById(id) {
    return api.get(`/restaurants/${id}`)
  },
  
  // getAvailability
  getAvailability(id, date, time) {
    return api.get(`/restaurants/${id}/availability`, {
      params: { date, time }
    })
  }
}

