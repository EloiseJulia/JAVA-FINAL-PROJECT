package com.restaurant.restaurant_api.dto;

import com.restaurant.restaurant_api.model.ReservationStatus;
import java.time.LocalDateTime;

public record ReservationResponse(
        Long id,
        LocalDateTime reservationTime,
        int numberOfGuests,
        ReservationStatus status,
        String customerName,
        String restaurantName,
        String tableNumber) {
}