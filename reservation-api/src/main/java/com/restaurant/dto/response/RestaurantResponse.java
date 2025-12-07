package com.restaurant.dto.response;

import com.fasterxml.jackson.annotation.JsonFormat;

import java.time.LocalTime;
import java.util.List;

public record RestaurantResponse(
        Long id,
        String name,
        String address,
        String phone,
        @JsonFormat(pattern = "HH:mm")
        LocalTime openingTime,
        @JsonFormat(pattern = "HH:mm")
        LocalTime closingTime,
        List<TableResponse> tables
) {
    public record TableResponse(
            Long id,
            String tableNumber,
            Integer capacity
    ) {
    }
}

