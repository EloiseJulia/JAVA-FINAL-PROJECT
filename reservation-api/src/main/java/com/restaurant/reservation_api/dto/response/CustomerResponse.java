package com.restaurant.reservation_api.dto.response;

import java.util.List;

public record CustomerResponse(
    Long id,
    String name,
    String email,
    String phone,
    List<ReservationSummaryResponse> reservations
) {
}

