package com.restaurant.reservation_api.dto.response;

import com.restaurant.reservation_api.model.Restaurant;
import java.time.LocalTime;
import java.util.List;
import java.util.stream.Collectors;

public record RestaurantResponse(
        Long id,
        String name,
        String address,
        String phoneNumber,
        LocalTime openingTime,
        LocalTime closingTime,
        List<RestaurantTableResponse> tables) {
    public static RestaurantResponse fromEntity(Restaurant restaurant) {
        List<RestaurantTableResponse> tableDtos = null;

        if (restaurant.getTables() != null) {
            tableDtos = restaurant.getTables().stream()
                    .map(RestaurantTableResponse::fromEntity)
                    .collect(Collectors.toList());
        }

        return new RestaurantResponse(
                restaurant.getId(),
                restaurant.getName(),
                restaurant.getAddress(),
                restaurant.getPhoneNumber(),
                restaurant.getOpeningTime(),
                restaurant.getClosingTime(),
                tableDtos);
    }
}