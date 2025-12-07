package com.restaurant.reservationapi.dto.request;

import jakarta.validation.constraints.Future;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import java.time.LocalDateTime;

public record ReservationRequestDTO(
        @NotNull Long customerId,
        @NotNull Long tableId,
        @NotNull @Future LocalDateTime reservationTime,
        @Min(1) int numGuests) {
}
