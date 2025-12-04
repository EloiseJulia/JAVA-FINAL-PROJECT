package com.restaurant.reservation_api.service;

import com.restaurant.reservation_api.dto.request.CreateReservationRequest;
import com.restaurant.reservation_api.dto.response.ReservationSummaryResponse;
import com.restaurant.reservation_api.model.Reservation;
import com.restaurant.reservation_api.model.ReservationStatus;
import java.util.List;

public interface ReservationService {
    Reservation createReservation(CreateReservationRequest request);
    Reservation getReservationById(Long id);
    Reservation cancelReservation(Long id);
    List<ReservationSummaryResponse> getCustomerReservations(Long customerId);
    Reservation getReservationByCode(String reservationCode);
    boolean isReservationValidForCancellation(Reservation reservation);
}