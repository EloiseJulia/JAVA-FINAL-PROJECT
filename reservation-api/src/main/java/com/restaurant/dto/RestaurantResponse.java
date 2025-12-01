package com.restaurant.dto;

import java.time.LocalTime;
import java.util.List;

public record RestaurantResponse(
        Long id,
        String name,
        String address,
        String phoneNumber,
        LocalTime openTime,
        LocalTime closeTime,
        List<RestaurantTableResponse> tables
) {}
