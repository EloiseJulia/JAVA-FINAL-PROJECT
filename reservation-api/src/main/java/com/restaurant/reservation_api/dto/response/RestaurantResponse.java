package com.restaurant.reservation_api.dto.response;

import java.time.LocalTime;
import java.util.List;

/**
 * Response DTO for Restaurant entity.
 * Used when returning restaurant data to the client.
 * Contains only the information needed by the frontend.
 */
public record RestaurantResponse(
        Long id,
        String name,
        String address,
        String phone,
        LocalTime openingTime,
        LocalTime closingTime,
        List<TableResponse> tables) {
}