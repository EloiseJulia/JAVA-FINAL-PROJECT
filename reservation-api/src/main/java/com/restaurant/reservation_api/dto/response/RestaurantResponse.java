package com.restaurant.reservation_api.dto.response;

import com.restaurant.reservation_api.model.Restaurant;
import java.time.LocalTime;
import java.util.List;

public record RestaurantResponse(
                Long id,
                String name,
                String address,
                String phoneNumber,
                LocalTime openingTime,
                LocalTime closingTime,
                Double averageRating,
                List<RestaurantTableResponse> tables) {

        public static RestaurantResponse fromEntity(Restaurant restaurant, Double averageRating) {
                List<RestaurantTableResponse> tableDtos = (restaurant.getTables() != null)
                                ? restaurant.getTables().stream()
                                                .map(RestaurantTableResponse::fromEntity)
                                                .toList()
                                : List.of();
                return new RestaurantResponse(
                                restaurant.getId(),
                                restaurant.getName(),
                                restaurant.getAddress(),
                                restaurant.getPhoneNumber(),
                                restaurant.getOpeningTime(),
                                restaurant.getClosingTime(),
                                averageRating,
                                tableDtos);
        }
}