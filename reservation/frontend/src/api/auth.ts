import api from './client';

export type AuthResponse = {
  token: string;
  username: string;
  role: string;
};

export async function login(username: string, password: string) {
  const res = await api.post<AuthResponse>('/api/auth/login', { username, password });
  return res.data;
}

export async function register(username: string, email: string, password: string) {
  const res = await api.post<AuthResponse>('/api/auth/register', { username, email, password });
  return res.data;
}

export async function refresh(token: string) {
  const res = await api.post<AuthResponse>('/api/auth/refresh', null, {
    headers: { Authorization: `Bearer ${token}` }
  });
  return res.data;
}
