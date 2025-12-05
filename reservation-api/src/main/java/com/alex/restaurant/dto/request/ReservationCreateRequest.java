package com.alex.restaurant.dto.request;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;  // FIXED: Generates getCustomerId(), getTableId(), etc.
import lombok.NoArgsConstructor;

import java.time.LocalDate;
import java.time.LocalTime;

@Data  // FIXED: Auto-generates all getters
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ReservationCreateRequest {
    @NotNull(message = "Customer ID is required")
    private Long customerId;

    @NotNull(message = "Table ID is required")
    private Long tableId;

    @NotNull(message = "Date is required")
    private LocalDate date;

    @NotNull(message = "Start time is required")
    private LocalTime startTime;

    @Positive(message = "Number of guests must be positive")
    @Min(value = 1, message = "At least 1 guest required")
    private int guests;
}