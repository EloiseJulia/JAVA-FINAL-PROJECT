package com.restaurant.reservation_api.dto.response;

public record TableResponse(
        Long id,
        int tableNumber,
        int capacity,
        Long restaurantId,
        String restaurantName
) {
    public static TableResponse from(com.restaurant.reservation_api.model.Table t) {
        return new TableResponse(
                t.getId(),
                t.getTableNumber(),
                t.getCapacity(),
                t.getRestaurant().getId(),
                t.getRestaurant().getName()
        );
    }
}