package com.restaurant.reservation_api.dto.request;

import com.fasterxml.jackson.annotation.JsonFormat;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

import java.time.LocalDate;
import java.time.LocalTime;

public record CreateReservationRequest(
        @NotNull(message = "Reservation date is required") @JsonFormat(pattern = "yyyy-MM-dd") LocalDate reservationDate,

        @NotNull(message = "Reservation time is required") @JsonFormat(pattern = "HH:mm") LocalTime reservationTime,

        @Min(value = 1, message = "Number of guests must be at least 1") Integer numberOfGuests,

        @NotNull(message = "Customer ID is required") Long customerId,

        @NotNull(message = "Table ID is required") Long tableId) {
}