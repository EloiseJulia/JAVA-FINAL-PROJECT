import axios from 'axios';

const api = axios.create({
  baseURL: 'http://localhost:8080'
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
  const res = await api.post('/api/auth/login', { email, password });
  return res.data;
}

export async function fetchRestaurants() {
  const res = await api.get('/api/restaurants');
  return res.data;
}

export async function fetchRestaurantDetails(id) {
  const res = await api.get(`/api/restaurants/${id}`);
  return res.data;
}

export async function createReservation(payload) {
  const res = await api.post('/api/reservations', payload);
  return res.data;
}

export async function fetchMyReservations(customerId) {
  const res = await api.get(`/api/customers/${customerId}/reservations`);
  return res.data;
}

export async function cancelReservation(id) {
  const res = await api.patch(`/api/reservations/${id}/cancel`);
  return res.data;
}

export async function fetchMe() {
  const res = await api.get('/api/auth/me');
  return res.data;
}


