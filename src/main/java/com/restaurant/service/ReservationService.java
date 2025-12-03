package com.restaurant.service;

import com.restaurant.dto.request.CreateReservationRequest;
import com.restaurant.dto.response.ReservationResponse;
import java.util.List;

// ReservationService Interface
public interface ReservationService {

    ReservationResponse createReservation(CreateReservationRequest request);

    ReservationResponse cancelReservation(Long reservationId);

    ReservationResponse getReservationById(Long reservationId);

    List<ReservationResponse> findReservationsByCustomerId(Long customerId);
}