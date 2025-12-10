import axios from './axios'

export const reservationApi = {
  getAll() {
    return axios.get('/reservations')
  },
  
  getById(id) {
    return axios.get(`/reservations/${id}`)
  },
  
  create(data) {
    return axios.post('/reservations', data)
  },
  
  update(id, data) {
    return axios.put(`/reservations/${id}`, data)
  },
  
  delete(id) {
    return axios.delete(`/reservations/${id}`)
  },
  
  getByCustomer(customerId) {
    return axios.get(`/reservations/customer/${customerId}`)
  }
}
