package com.restaurant.reservation_api.dto.response;

import java.util.List;

public record RestaurantResponse(
        Long id,
        String name,
        String address,
        String phone,
        String email,
        String openingTime,
        String closingTime,
        Double averageRating,
        Integer reviewCount,
        List<TableResponse> tables) {
}