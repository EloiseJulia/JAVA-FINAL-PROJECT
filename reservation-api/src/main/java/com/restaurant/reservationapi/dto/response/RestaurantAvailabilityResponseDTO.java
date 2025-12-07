package com.restaurant.reservationapi.dto.response;

import java.time.LocalDateTime;
import java.util.List;

public record RestaurantAvailabilityResponseDTO(
        Long restaurantId,
        LocalDateTime reservationTime,
        int numGuests,
        List<TableSummaryDTO> availableTables) {
}
