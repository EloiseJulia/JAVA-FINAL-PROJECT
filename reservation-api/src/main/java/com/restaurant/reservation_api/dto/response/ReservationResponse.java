package com.restaurant.reservation_api.dto.response;

import com.restaurant.reservation_api.model.ReservationStatus;

import java.time.LocalDateTime;

public record ReservationResponse(
    Long id,
    Long customerId,
    String customerName,
    String customerEmail,
    Long tableId,
    Integer tableNumber,
    Long restaurantId,
    String restaurantName,
    LocalDateTime reservationDateTime,
    Integer numberOfGuests,
    ReservationStatus status
) {
}

