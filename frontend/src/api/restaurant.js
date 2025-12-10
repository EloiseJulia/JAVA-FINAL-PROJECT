import axios from './axios'

export const restaurantApi = {
  getAll() {
    return axios.get('/restaurants')
  },
  
  getById(id) {
    return axios.get(`/restaurants/${id}`)
  },
  
  create(data) {
    return axios.post('/restaurants', data)
  },
  
  update(id, data) {
    return axios.put(`/restaurants/${id}`, data)
  },
  
  delete(id) {
    return axios.delete(`/restaurants/${id}`)
  }
}
