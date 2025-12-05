package com.restaurant.reservation_api.dto.response;

import com.restaurant.reservation_api.model.Role;

public record AuthResponse(
                String token,
                String username,
                String email,
                Role role,
                Long customerId) {
}