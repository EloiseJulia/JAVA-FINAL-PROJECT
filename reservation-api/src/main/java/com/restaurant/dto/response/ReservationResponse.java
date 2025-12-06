package com.restaurant.dto.response;

import com.restaurant.model.ReservationStatus;
import java.time.LocalDateTime;

public record ReservationResponse(
        Long id,
        Long restaurantId,
        Long tableId,
        Long customerId,
        LocalDateTime startTime,
        LocalDateTime endTime,
        int partySize,
        ReservationStatus status,
        int customerLoyaltyPoints // Add customer's loyalty points to the response
) {
}
