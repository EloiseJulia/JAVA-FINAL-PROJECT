package com.restaurant.reservation_api.dto.request;

import jakarta.validation.constraints.*;

public record CreateReviewRequest(
        @NotNull Long reservationId,
        @NotNull @Min(1) @Max(5) Integer rating,
        String comment) {
}