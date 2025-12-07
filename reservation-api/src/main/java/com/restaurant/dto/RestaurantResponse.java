package com.restaurant.dto;

import java.time.LocalTime;
import java.util.List;

public record RestaurantResponse(
        Long id,
        String name,
        String address,
        String phoneNumber,
        LocalTime openingTime,
        LocalTime closingTime,
        List<TableResponse> tables
) {
}
