package com.restaurant.dto.response;

public record AuthResponse(
        String token,
        String role,
        Long customerId
) {
}
