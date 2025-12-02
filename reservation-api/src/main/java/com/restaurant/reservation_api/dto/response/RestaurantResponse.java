package com.restaurant.reservation_api.dto.response;

import java.time.LocalTime;

public record RestaurantResponse(
        Long id,
        String name,
        String address,
        String phone,
        LocalTime openingTime,
        LocalTime closingTime
) {
}


