package com.restaurant.reservationapi.dto.request;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

public record ReviewRequestDTO(
        @NotNull Long reservationId,
        @NotNull @Min(1) @Max(5) int rating,
        String comment) {
}

