package com.restaurant.dto;

import java.time.LocalDateTime;

public record ReservationResponse(
        Long id,
        String restaurantName,
        String customerName,
        Integer tableNumber,
        LocalDateTime reservationTime,
        Integer numberOfGuests,
        String status
) {
}
