package com.restaurant.dto.request;

import jakarta.validation.constraints.*;
import java.time.LocalDate;
import java.time.LocalDateTime;

public record CreateReservationRequest(
                @NotNull(message = "Table ID is required") long tableId, // ← 改成 long（基本类型）

                @NotNull(message = "Customer ID is required") long customerId, // ← 改成 long（基本类型）

                @NotNull(message = "Date is required") @FutureOrPresent LocalDate date,

                @NotNull(message = "Start time is required") LocalDateTime startTime,

                @Min(value = 1, message = "Guest count must be at least 1") int guestCount) {
}