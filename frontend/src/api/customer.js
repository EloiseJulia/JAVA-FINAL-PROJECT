import api from './index'

// 客户相关 API 接口
export const customerApi = {
  // 创建客户（管理员操作）
  create(data) {
    return api.post('/customers', data)
  },
  
  // 根据 ID 获取客户资料
  getById(id) {
    return api.get(`/customers/${id}`)
  },
  
  // 获取客户的所有预订历史
  getReservations(id) {
    return api.get(`/customers/${id}/reservations`)
  }
}

