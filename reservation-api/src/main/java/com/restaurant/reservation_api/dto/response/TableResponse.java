package com.restaurant.reservation_api.dto.response;

/**
 * Response DTO for RestaurantTable entity.
 * Sent when listing tables (either standalone or inside RestaurantResponse).
 */
public record TableResponse(
        Long id,
        int tableNumber,
        int capacity,
        Long restaurantId,
        String restaurantName) {
}