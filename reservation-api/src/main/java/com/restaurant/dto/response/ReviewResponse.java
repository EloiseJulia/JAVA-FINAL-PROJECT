package com.restaurant.dto.response;

import java.time.LocalDateTime;

public record ReviewResponse(
        Long id,
        Long restaurantId,
        Long reservationId,
        Long customerId,
        int rating,
        String comment,
        LocalDateTime createdAt
) {
}
