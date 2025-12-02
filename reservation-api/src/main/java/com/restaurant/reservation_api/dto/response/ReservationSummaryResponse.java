package com.restaurant.reservation_api.dto.response;

import com.restaurant.reservation_api.model.ReservationStatus;

import java.time.LocalDateTime;

public record ReservationSummaryResponse(
    Long id,
    Long tableId,
    Integer tableNumber,
    String restaurantName,
    LocalDateTime reservationDateTime,
    Integer numberOfGuests,
    ReservationStatus status
) {
}

