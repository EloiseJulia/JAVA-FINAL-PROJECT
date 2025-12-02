package com.restaurant.dto.request;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Future;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

import java.time.LocalDateTime;

@Schema(description = "Request to create a new reservation")
public record CreateReservationRequest(
    @Schema(description = "Table ID", example = "1", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotNull(message = "Table ID is required")
    Long tableId,
    
    @Schema(description = "Customer ID", example = "1", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotNull(message = "Customer ID is required")
    Long customerId,
    
    @Schema(description = "Reservation date and time (must be in the future)", example = "2025-12-15T18:00:00", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotNull(message = "Reservation time is required")
    @Future(message = "Reservation time must be in the future")
    LocalDateTime reservationTime,
    
    @Schema(description = "Number of guests (must not exceed table capacity)", example = "2", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotNull(message = "Number of guests is required")
    @Min(value = 1, message = "Number of guests must be at least 1")
    Integer numberOfGuests
) {
}

