package com.restaurant.reservation_api.dto;

import java.time.LocalTime;
import java.util.List;

public record RestaurantDTO(
    Long id,
    String name,
    String address,
    String phone,
    LocalTime openingTime,
    LocalTime closingTime,
    List<TableDTO> tables
) {
}

