package com.restaurant.dto;

public record ReviewResponse(
        Long id,
        Long restaurantId,
        Long reservationId,
        Long customerId,
        Integer rating,
        String comment
) {
}
