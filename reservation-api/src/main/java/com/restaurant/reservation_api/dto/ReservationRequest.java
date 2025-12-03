package com.restaurant.reservation_api.dto;

import java.time.LocalDateTime;

public record ReservationRequest(
        Long customerId,
        Long tableId,
        LocalDateTime dateTime,
        Integer guestCount) {
}