import api from './index'

// 认证相关 API 接口
export const authApi = {
  // 用户注册
  register(data) {
    return api.post('/auth/register', data)
  },
  
  // 用户登录
  login(data) {
    return api.post('/auth/login', data)
  },
  
  // 刷新 token（已删除，保留接口以防需要）
  refresh(data) {
    return api.post('/auth/refresh', data)
  }
}

