package com.restaurant.dto;

import java.time.LocalTime;

public record RestaurantResponse(
        Long id,
        String name,
        String address,
        String phoneNumber,
        LocalTime openingTime,
        LocalTime closingTime
) {
}
