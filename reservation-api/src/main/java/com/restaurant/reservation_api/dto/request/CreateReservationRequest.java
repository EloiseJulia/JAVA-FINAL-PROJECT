package com.restaurant.reservation_api.dto.request;

import jakarta.validation.constraints.*;
import java.time.LocalDateTime;

public record CreateReservationRequest(
        @NotNull Long customerId,
        @NotNull Long tableId,
        @NotNull @FutureOrPresent LocalDateTime reservationTime,
        @Min(1) int guests
) {}