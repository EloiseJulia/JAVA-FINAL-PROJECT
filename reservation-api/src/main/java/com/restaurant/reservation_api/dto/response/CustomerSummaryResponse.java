package com.restaurant.reservation_api.dto.response;

public record CustomerSummaryResponse(
    Long id,
    String name,
    String email,
    String phone
) {
}

