package com.restaurant.reservation_api.model.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import java.time.LocalDate;
import java.time.LocalTime;

public record CreateReservationRequest(
        @NotNull Long customerId,
        @NotNull Long diningTableId,
        @NotNull Long restaurantId,
        @NotNull LocalDate date,
        @NotNull LocalTime startTime,
        @Min(1) int partySize
) {
}
