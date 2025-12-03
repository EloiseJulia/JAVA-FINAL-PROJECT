package com.example.restaurant_reservation_system.dto.response;

import java.time.LocalTime;
import java.util.List;

public record RestaurantResponse(
        Long id,
        String name,
        String address,
        LocalTime openingTime,
        LocalTime closingTime,
        List<TableResponse> tables
) {
    public static RestaurantResponse fromEntity(com.example.restaurant_reservation_system.model.Restaurant restaurant) {
        List<TableResponse> tableResponses = restaurant.getTables().stream()
                .map(TableResponse::fromEntity)
                .toList();
        return new RestaurantResponse(
                restaurant.getId(),
                restaurant.getName(),
                restaurant.getAddress(),
                restaurant.getOpeningTime(),
                restaurant.getClosingTime(),
                tableResponses
        );
    }
}
