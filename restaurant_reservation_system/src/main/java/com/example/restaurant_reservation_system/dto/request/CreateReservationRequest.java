package com.example.restaurant_reservation_system.dto.request;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

import java.time.LocalDateTime;

public record CreateReservationRequest(
        @NotNull Long customerId,
        @NotNull Long tableId,
        @NotNull LocalDateTime reservationTime,
        @Min(1) int numberOfGuests
) {}