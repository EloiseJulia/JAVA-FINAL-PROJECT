import api from './index'

// 预订相关 API 接口
export const reservationApi = {
  // 创建预订
  create(data) {
    return api.post('/reservations', data)
  },
  
  // 根据 ID 获取预订详情
  getById(id) {
    return api.get(`/reservations/${id}`)
  },
  
  // 根据客户ID获取该客户的所有预订
  getByCustomerId(customerId) {
    return api.get(`/customers/${customerId}/reservations`)
  },
  
  // 取消预订
  cancel(id) {
    return api.post(`/reservations/${id}/cancel`)
  },
  
  // 管理员/店长操作：确认预订
  confirm(id) {
    return api.post(`/reservations/${id}/confirm`)
  },
  
  // 管理员/店长操作：完成预订
  complete(id) {
    return api.post(`/reservations/${id}/complete`)
  },
  
  // 管理员/店长操作：标记为未到
  markNoShow(id) {
    return api.post(`/reservations/${id}/no-show`)
  }
}

