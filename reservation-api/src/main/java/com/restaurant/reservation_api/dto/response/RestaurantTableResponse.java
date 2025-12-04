package com.restaurant.reservation_api.dto.response;

import com.restaurant.reservation_api.model.RestaurantTable;

public record RestaurantTableResponse(
        Long id,
        Integer tableNumber,
        Integer capacity) {
    public static RestaurantTableResponse fromEntity(RestaurantTable table) {
        return new RestaurantTableResponse(
                table.getId(),
                table.getTableNumber(),
                table.getCapacity());
    }
}