package com.restaurant.service;

import com.restaurant.dto.CreateReservationRequest;
import com.restaurant.dto.ReservationResponse;
import com.restaurant.model.Reservation;
import com.restaurant.model.ReservationStatus;

import java.time.LocalDate;
import java.util.List;

public interface ReservationService {
    
    ReservationResponse createReservation(CreateReservationRequest request);
    
    ReservationResponse getReservationById(Long id);
    
    List<ReservationResponse> getReservationsByCustomer(Long customerId);
    
    List<ReservationResponse> getReservationsByRestaurantAndDate(Long restaurantId, LocalDate date);
    
    ReservationResponse cancelReservation(Long reservationId);
    
    ReservationResponse confirmReservation(Long reservationId);
    
    boolean isTableAvailable(Long tableId, LocalDate date, String time);
    
    List<Reservation> findConflictingReservations(Long tableId, LocalDate date, String time);
}
