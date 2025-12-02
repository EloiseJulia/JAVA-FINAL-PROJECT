package com.restaurant.reservation_api.dto.response;

import com.restaurant.reservation_api.model.enums.ReservationStatus;

import java.time.LocalDateTime;

public record ReservationResponse(
        Long id,
        LocalDateTime reservationDateTime,
        Integer numberOfGuests,
        ReservationStatus status,
        Long customerId,
        Long tableId,
        Long restaurantId,
        LocalDateTime createdAt
) {
}


