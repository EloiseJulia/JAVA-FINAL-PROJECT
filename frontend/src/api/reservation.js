import api from './index'

export const reservationApi = {
  create(data) {
    return api.post('/reservations', data)
  },
  
  getById(id) {
    return api.get(`/reservations/${id}`)
  },
  
  getByCustomerId(customerId) {
    return api.get(`/customers/${customerId}/reservations`)
  },
  
  cancel(id) {
    return api.post(`/reservations/${id}/cancel`)
  },
  
  // Admin only operations
  confirm(id) {
    return api.post(`/reservations/${id}/confirm`)
  },
  
  complete(id) {
    return api.post(`/reservations/${id}/complete`)
  },
  
  markNoShow(id) {
    return api.post(`/reservations/${id}/no-show`)
  }
}

