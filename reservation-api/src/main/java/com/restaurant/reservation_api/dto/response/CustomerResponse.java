package com.restaurant.reservation_api.dto.response;

public record CustomerResponse(
        Long id,
        String fullName,
        String email,
        String phone) {
}