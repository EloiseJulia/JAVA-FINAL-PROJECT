import api from './index'

// API for customer
export const customerApi = {
  // create
  create(data) {
    return api.post('/customers', data)
  },
  
  // getById
  getById(id) {
    return api.get(`/customers/${id}`)
  },
  
  // getReservations
  getReservations(id) {
    return api.get(`/customers/${id}/reservations`)
  }
}

