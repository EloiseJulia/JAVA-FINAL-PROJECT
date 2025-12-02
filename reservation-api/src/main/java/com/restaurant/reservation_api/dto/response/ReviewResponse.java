package com.restaurant.reservation_api.dto.response;

import java.time.LocalDateTime;

public record ReviewResponse(
        Long id,
        Integer rating,
        String comment,
        Long customerId,
        Long restaurantId,
        Long reservationId,
        LocalDateTime createdAt
) {
}


