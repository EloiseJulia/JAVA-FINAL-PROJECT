package com.restaurant.reservation_api.dto.response;

import java.time.LocalDateTime;

public record ReviewResponse(
    Long id,
    Long reservationId,
    Long restaurantId,
    String restaurantName,
    String customerName,
    Integer rating,
    String comment,
    LocalDateTime createdAt
) {
}

