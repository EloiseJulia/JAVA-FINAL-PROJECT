package com.restaurant.reservation_api.dto.response;

import java.time.LocalTime;
import java.util.List;

public record RestaurantResponse(
        Long id,
        String name,
        String address,
        String phone,
        LocalTime openingTime,
        LocalTime closingTime,
        List<TableResponse> tables
) {
    public static RestaurantResponse from(com.restaurant.reservation_api.model.Restaurant r) {
        var tables = r.getTables().stream()
                .map(TableResponse::from)
                .toList();
        return new RestaurantResponse(
                r.getId(), r.getName(), r.getAddress(), r.getPhone(),
                r.getOpeningTime(), r.getClosingTime(), tables);
    }
}