package com.restaurant.dto.request;

import jakarta.validation.constraints.*;
import java.time.LocalDate;
import java.time.LocalTime;

public record CreateReservationRequest(
        @NotNull Long customerId,
        @NotNull Long tableId,
        @NotNull @FutureOrPresent LocalDate reservationDate,
        @NotNull LocalTime reservationTime,
        @Min(1) @Max(20) int guestCount) {
}