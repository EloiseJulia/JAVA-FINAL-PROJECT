package com.example.reservation_api.service;

import java.util.List;

import com.example.reservation_api.dto.request.CreateReservationRequest;
import com.example.reservation_api.dto.response.ReservationResponse;

public interface ReservationService {

    ReservationResponse createReservation(CreateReservationRequest request);
    List<ReservationResponse> getCustomerReservations(Long customerId); 
    
    // 取消预订
    ReservationResponse cancelReservation(Long reservationId);
}