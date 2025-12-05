package com.restaurant.reservation_api.dto;

public record AuthResponse(
    String token,
    String username,
    String role
) {
}

