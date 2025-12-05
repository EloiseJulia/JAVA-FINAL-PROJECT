package com.restaurant.reservation_api.dto.response;

import java.util.List;

public record AvailabilityResponse(
        boolean available,
        List<TableResponse> availableTables,
        String message) {
}