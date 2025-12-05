package com.restaurant.reservation_api.dto.response;

public record TableSuggestionResponse(
        Long tableId,
        String tableNumber,
        Integer capacity,
        boolean isAvailable,
        String status,
        Double suitabilityScore) {
}