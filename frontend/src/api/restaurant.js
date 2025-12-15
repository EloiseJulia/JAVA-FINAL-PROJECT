import api from './index'

export const restaurantApi = {
  getAll() {
    return api.get('/restaurants')
  },
  
  getById(id) {
    return api.get(`/restaurants/${id}`)
  },
  
  getAvailability(id, date, time) {
    return api.get(`/restaurants/${id}/availability`, {
      params: { date, time }
    })
  }
}

