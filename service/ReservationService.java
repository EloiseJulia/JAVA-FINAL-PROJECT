package com.restaurant.reservationapi.service;

import com.restaurant.reservationapi.dto.request.CreateReservationRequest;
import com.restaurant.reservationapi.dto.response.ReservationResponse;

import java.util.List;

public interface ReservationService {

    ReservationResponse createReservation(CreateReservationRequest request);

    ReservationResponse getReservation(Long id);

    List<ReservationResponse> getReservationsForCustomer(Long customerId);

    void cancelReservation(Long id);
}
