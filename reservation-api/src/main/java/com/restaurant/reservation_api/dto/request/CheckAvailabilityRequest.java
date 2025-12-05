package com.restaurant.reservation_api.dto.request;

import com.fasterxml.jackson.annotation.JsonFormat;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

import java.time.LocalDate;
import java.time.LocalTime;

public record CheckAvailabilityRequest(
        @NotNull(message = "Date is required") @JsonFormat(pattern = "yyyy-MM-dd") LocalDate date,

        @NotNull(message = "Time is required") @JsonFormat(pattern = "HH:mm") LocalTime time,

        @Min(value = 1, message = "Number of guests must be at least 1") Integer numberOfGuests) {
}