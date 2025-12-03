package com.restaurant.reservation_api.dto.request;

import java.time.LocalTime;

public record CreateRestaurantRequest(
        String name,
        String address,
        String phone,
        LocalTime openingTime,
        LocalTime closingTime
) {}