package com.restaurant.dto.request;

import jakarta.validation.constraints.Future;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import java.time.LocalDateTime;

public record CreateReservationRequest(
        @NotNull(message = "Table id is required")
        Long tableId,
        @NotNull(message = "Customer id is required")
        Long customerId,
        @NotNull(message = "Start time is required")
        @Future(message = "Start time must be in the future")
        LocalDateTime startTime,
        @NotNull(message = "End time is required")
        @Future(message = "End time must be in the future")
        LocalDateTime endTime,
        @Positive(message = "Party size must be positive")
        int partySize
) {
}
