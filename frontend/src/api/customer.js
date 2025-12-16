import api from './index'

export const customerApi = {
  create(data) {
    return api.post('/customers', data)
  },
  
  getById(id) {
    return api.get(`/customers/${id}`)
  },
  
  getReservations(id) {
    return api.get(`/customers/${id}/reservations`)
  }
}

