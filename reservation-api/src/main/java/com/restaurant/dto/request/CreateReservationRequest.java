package com.restaurant.dto.request;

import jakarta.validation.constraints.*;

import java.time.LocalDate;
import java.time.LocalDateTime;

public record CreateReservationRequest(
        @NotNull Long tableId,
        @NotNull Long customerId,
        @NotNull @FutureOrPresent LocalDate date,
        @NotNull LocalDateTime startTime,
        @Min(1) int guestCount) {
}