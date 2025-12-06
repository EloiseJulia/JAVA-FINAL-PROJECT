package com.example.reservation_api.service;

import com.example.reservation_api.dto.request.CreateReservationRequest;
import com.example.reservation_api.dto.response.ReservationResponse;

public interface ReservationService {

    ReservationResponse createReservation(CreateReservationRequest request);

}