import api from './index'

// API for reservation
export const reservationApi = {
  // create
  create(data) {
    return api.post('/reservations', data)
  },
  
  // getById
  getById(id) {
    return api.get(`/reservations/${id}`)
  },
  
  // getByCustomerId
  getByCustomerId(customerId) {
    return api.get(`/customers/${customerId}/reservations`)
  },
  
  // cancel
  cancel(id) {
    return api.post(`/reservations/${id}/cancel`)
  },
  
  // confirm(admin/manager)
  confirm(id) {
    return api.post(`/reservations/${id}/confirm`)
  },
  
  // complete(admin/manager)
  complete(id) {
    return api.post(`/reservations/${id}/complete`)
  },
  
  // markNoShow(admin/manager)
  markNoShow(id) {
    return api.post(`/reservations/${id}/no-show`)
  }
}

