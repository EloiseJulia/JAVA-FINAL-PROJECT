package com.restaurant.dto.request;

import java.time.*;

import jakarta.validation.constraints.*;

public class UpdateReservationRequest {
    @NotNull
    private Long reservationId;

    @NotNull
    private Long customerId;

    @NotNull
    private Long tableId;

    @NotNull
    @FutureOrPresent
    private LocalDate reservationDate;

    @NotNull
    private LocalTime starTime;

    @NotNull
    private LocalTime endTime;

    @NotNull
    @Min(value = 1)
    @Max(value = 20)
    private Integer numberOfGuests;

    @Size(max = 500)
    private String specialRequests;

}
