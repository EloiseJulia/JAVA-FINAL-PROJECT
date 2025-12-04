package com.restaurant.reservation_api.dto.request;

import jakarta.validation.constraints.Future;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import java.time.LocalDateTime;

public record ReservationRequest(
                @NotNull(message = "Customer ID is required") Long customerId,

                @NotNull(message = "Table ID is required") Long tableId,

                @NotNull(message = "Date and time is required") @Future(message = "Reservation must be in the future") LocalDateTime dateTime,

                @NotNull(message = "Guest count is required") @Min(value = 1, message = "Guest count must be at least 1") Integer guestCount) {
}