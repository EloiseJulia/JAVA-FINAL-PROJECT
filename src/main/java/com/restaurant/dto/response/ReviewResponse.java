package com.restaurant.dto.response;

import java.time.LocalDateTime;

public record ReviewResponse(
    Long id,
    Integer rating,
    String comment,
    LocalDateTime createdAt,
    Long restaurantId,
    String restaurantName,
    Long customerId,
    String customerName,
    Long reservationId
) {
}

