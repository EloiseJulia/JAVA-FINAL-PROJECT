package com.restaurant.reservation_api.dto.response;

import java.util.List;

/**
 * Response DTO for Customer entity.
 * Includes customer's reservation history when requested.
 */
public record CustomerResponse(
        Long id,
        String name,
        String email,
        String phone,
        List<ReservationResponse> reservations) {
    // Convenience constructor if you don't want to send reservations every time
    public CustomerResponse(Long id, String name, String email, String phone) {
        this(id, name, email, phone, null);
    }
}
