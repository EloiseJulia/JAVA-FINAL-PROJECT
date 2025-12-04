package com.restaurant.reservation_api.model.dto;

import java.time.LocalDate;
import java.time.LocalTime;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

public record CreateReservationRequest(
        @NotNull Long customerId,
        @NotNull Long diningTableId,
        @NotNull Long restaurantId,
        @NotNull LocalDate date,
        @NotNull LocalTime startTime,
        @Min(1) int partySize
) {
        //  create reservation DTO
}
