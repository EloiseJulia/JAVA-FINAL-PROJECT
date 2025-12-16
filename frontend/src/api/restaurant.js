import api from './index'

// 餐厅相关 API 接口
export const restaurantApi = {
  // 获取所有餐厅列表
  getAll() {
    return api.get('/restaurants')
  },
  
  // 根据 ID 获取餐厅详细信息（包括所有桌子）
  getById(id) {
    return api.get(`/restaurants/${id}`)
  },
  
  // 查询指定日期和时间段的桌子可用性
  getAvailability(id, date, time) {
    return api.get(`/restaurants/${id}/availability`, {
      params: { date, time }
    })
  }
}

