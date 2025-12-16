package com.restaurant.reservationapi.dto.response;

import java.time.LocalTime;
import java.util.List;

public record RestaurantResponseDTO(
        Long id,
        String name,
        String address,
        String city,
        String phone,
        LocalTime openTime,
        LocalTime closeTime,
        List<TableSummaryDTO> tables,
        Double averageRating) {
}
