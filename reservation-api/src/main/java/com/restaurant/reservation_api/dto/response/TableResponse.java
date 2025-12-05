package com.restaurant.reservation_api.dto.response;

public record TableResponse(
        Long id,
        String tableNumber,
        Integer capacity,
        Long restaurantId) {
}