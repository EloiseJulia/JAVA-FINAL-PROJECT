import api from './client';
import { Reservation } from '../types';

export type CreateReservationPayload = {
  customerId: number;
  restaurantTableId: number;
  reservationDate: string;
  startTime: string;
  partySize: number;
};

export async function createReservation(payload: CreateReservationPayload) {
  const res = await api.post<Reservation>('/api/reservations', payload);
  return res.data;
}

export async function fetchReservations(customerId?: number) {
  const res = await api.get<Reservation[]>('/api/reservations', {
    params: { customerId }
  });
  return res.data;
}

export async function cancelReservation(id: number) {
  const res = await api.post<Reservation>(`/api/reservations/${id}/cancel`);
  return res.data;
}
