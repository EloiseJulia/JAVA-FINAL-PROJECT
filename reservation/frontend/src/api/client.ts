import axios from 'axios';

const api = axios.create({
  baseURL: import.meta.env.VITE_API_BASE || 'http://localhost:8090'
});

api.interceptors.request.use((config) => {
  const stored = localStorage.getItem('reservation_auth');
  if (stored) {
    const { token } = JSON.parse(stored);
    if (token) {
      config.headers = {
        ...config.headers,
        Authorization: `Bearer ${token}`
      };
    }
  }
  return config;
});

export default api;
