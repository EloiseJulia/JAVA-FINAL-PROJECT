import api from './client';
import { AvailabilitySlot, Restaurant } from '../types';

export async function fetchRestaurants() {
  const res = await api.get<Restaurant[]>('/api/restaurants');
  return res.data;
}

export async function fetchRestaurant(id: number) {
  const res = await api.get<Restaurant>(`/api/restaurants/${id}`);
  return res.data;
}

export async function fetchAvailability(id: number, date: string, time: string) {
  const res = await api.get<AvailabilitySlot[]>(`/api/restaurants/${id}/availability`, {
    params: { date, time }
  });
  return res.data;
}
