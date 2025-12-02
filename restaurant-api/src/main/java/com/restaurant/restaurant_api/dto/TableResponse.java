package com.restaurant.restaurant_api.dto;

public record TableResponse(
        Long id,
        String tableNumber,
        int capacity) {
}