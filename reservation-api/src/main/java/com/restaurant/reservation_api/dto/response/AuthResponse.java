package com.restaurant.reservation_api.dto.response;

public record AuthResponse(
    String token,
    String username,
    String role,
    String message
) {
}

