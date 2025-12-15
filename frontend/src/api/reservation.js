import api from './index'

export const reservationApi = {
  create(data) {
    return api.post('/reservations', data)
  },
  
  getByCustomerId(customerId) {
    return api.get(`/customers/${customerId}/reservations`)
  },
  
  cancel(id) {
    return api.post(`/reservations/${id}/cancel`)
  }
}

