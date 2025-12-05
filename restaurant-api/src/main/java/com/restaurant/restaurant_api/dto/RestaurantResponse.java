package com.restaurant.restaurant_api.dto;

import java.time.LocalTime;
import java.util.List;

public record RestaurantResponse(
                Long id,
                String name,
                String address,
                String phone,
                LocalTime openingTime,
                LocalTime closingTime,
                List<TableResponse> tables,
                List<ReviewResponse> reviews) {
}
