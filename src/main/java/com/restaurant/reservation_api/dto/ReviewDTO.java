package com.restaurant.reservation_api.dto;

import java.time.LocalDateTime;

public record ReviewDTO(
    Long id,
    CustomerDTO customer,
    Long restaurantId,
    Integer rating,
    String comment,
    LocalDateTime createdAt
) {
}

