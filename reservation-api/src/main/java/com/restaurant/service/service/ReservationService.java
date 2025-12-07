package com.restaurant.service;

import com.restaurant.dto.request.CreateReservationRequest;
import com.restaurant.dto.response.ReservationResponse;

import java.util.List;

public interface ReservationService {
    
    ReservationResponse createReservation(CreateReservationRequest request);
    
    ReservationResponse getReservationById(Long id);
    
    void cancelReservation(Long id);
    
    List<ReservationResponse> getCustomerReservations(Long customerId);
}

