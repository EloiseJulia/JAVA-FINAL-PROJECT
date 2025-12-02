package com.restaurant.dto.response;

import java.util.Set;

public record AuthResponse(
    String token,
    String type,
    Long id,
    String username,
    String email,
    Set<String> roles
) {
}

