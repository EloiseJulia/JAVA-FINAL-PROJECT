package com.restaurant.reservation_api.service;

import com.restaurant.reservation_api.model.dto.CreateReservationRequest;
import com.restaurant.reservation_api.model.dto.ReservationView;

public interface ReservationService {
    // reservation service API
    ReservationView create(CreateReservationRequest req);
    ReservationView get(Long id);
    void cancel(Long id);
}
