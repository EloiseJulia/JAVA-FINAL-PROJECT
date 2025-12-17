import axios from 'axios';

// 获取 API 基础 URL
const getBaseURL = () => {
  // 优先使用环境变量
  if (import.meta.env.VITE_API_BASE_URL) {
    return import.meta.env.VITE_API_BASE_URL;
  }
  // 开发环境使用 localhost:8080/api
  if (import.meta.env.DEV) {
    return 'http://localhost:8080/api';
  }
  // 生产环境使用 /api，通过 Nginx 代理
  return '/api';
};

const api = axios.create({
  baseURL: getBaseURL()
});

// Attach JWT token if present
api.interceptors.request.use((config) => {
  const token = localStorage.getItem('jwt');
  if (token) {
    config.headers.Authorization = `Bearer ${token}`;
  }
  return config;
});

export async function login(email, password) {
  const res = await api.post('/auth/login', { email, password });
  return res.data;
}

export async function fetchRestaurants() {
  const res = await api.get('/restaurants');
  return res.data;
}

export async function fetchRestaurantDetails(id) {
  const res = await api.get(`/restaurants/${id}`);
  return res.data;
}

export async function createReservation(payload) {
  const res = await api.post('/reservations', payload);
  return res.data;
}

export async function fetchMyReservations(customerId) {
  const res = await api.get(`/customers/${customerId}/reservations`);
  return res.data;
}

export async function cancelReservation(id) {
  const res = await api.patch(`/reservations/${id}/cancel`);
  return res.data;
}

export async function fetchMe() {
  const res = await api.get('/auth/me');
  return res.data;
}

export async function registerQuick(email) {
  const res = await api.post('/auth/register', {
    email,
    password: 'changeme123',
    name: 'New Guest'
  });
  return res.data;
}


