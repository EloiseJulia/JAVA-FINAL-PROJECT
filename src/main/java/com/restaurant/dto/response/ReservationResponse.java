package com.restaurant.dto.response;

import com.restaurant.model.ReservationStatus;

import java.time.LocalDateTime;

public record ReservationResponse(
    Long id,
    LocalDateTime reservationTime,
    Integer numberOfGuests,
    ReservationStatus status,
    Long tableId,
    Integer tableNumber,
    Long restaurantId,
    String restaurantName,
    Long customerId,
    String customerName
) {
}

