package com.restaurant.dto.response;

import java.time.LocalTime;
import java.util.List;

public record RestaurantWithRatingResponse(
    Long id,
    String name,
    String address,
    String phone,
    LocalTime openingTime,
    LocalTime closingTime,
    Double averageRating,
    Long reviewCount,
    List<TableResponse> tables
) {
}

