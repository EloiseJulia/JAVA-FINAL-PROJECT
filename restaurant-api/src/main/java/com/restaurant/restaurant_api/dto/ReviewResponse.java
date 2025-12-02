package com.restaurant.restaurant_api.dto;

import java.time.LocalDateTime;

public record ReviewResponse(
        Long id,
        String customerName,
        String restaurantName,
        int rating,
        String comment,
        LocalDateTime createdAt) {
}