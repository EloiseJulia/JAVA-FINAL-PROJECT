import axios from 'axios';

const apiClient = axios.create({
  baseURL: '/api', // 使用 Vite 代理转发到 localhost:8080
  headers: {
    'Content-Type': 'application/json'
  }
});

// 添加请求拦截器，如果有 token 自动带上
apiClient.interceptors.request.use(config => {
  const token = localStorage.getItem('userToken');
  if (token) {
    config.headers.Authorization = `Bearer ${token}`;
  }
  return config;
});

export default {
  // 餐厅相关
  getRestaurants() {
    return apiClient.get('/restaurants');
  },
  getRestaurant(id) {
    return apiClient.get(`/restaurants/${id}`);
  },
  checkAvailability(restaurantId, params) {
    // params: { startTime, endTime, partySize }
    return apiClient.get(`/restaurants/${restaurantId}/availability`, { params });
  },

  // 预订相关
  createReservation(data) {
    return apiClient.post('/reservations', data);
  },

  // 认证相关 (用于 Step 1 快速获取 Token)
  register(user) {
    return apiClient.post('/auth/register', user);
  },
  login(credentials) {
    return apiClient.post('/auth/login', credentials);
  },

  // Admin
  getCustomers() {
    return apiClient.get('/customers');
  },
  getCustomer(id) {
    return apiClient.get(`/customers/${id}`);
  },
  deleteCustomer(id) {
    return apiClient.delete(`/customers/${id}`);
  },
  getMonthlyReport() {
    return apiClient.get('/reports/monthly');
  },

  // Customer Actions
  getCustomerReservations(customerId) {
    return apiClient.get(`/customers/${customerId}/reservations`);
  },
  cancelReservation(reservationId) {
    return apiClient.post(`/reservations/${reservationId}/cancel`);
  },

  // Reviews
  createReview(reservationId, reviewData) {
    // reviewData: { rating, comment }
    return apiClient.post(`/reservations/${reservationId}/reviews`, reviewData);
  },
  getRestaurantReviews(restaurantId) {
    return apiClient.get(`/restaurants/${restaurantId}/reviews`);
  }
};
