package com.restaurant.dto.request;

import jakarta.validation.constraints.NotNull;

public record CancelReservationRequest(
        @NotNull Long reservationId) {
}