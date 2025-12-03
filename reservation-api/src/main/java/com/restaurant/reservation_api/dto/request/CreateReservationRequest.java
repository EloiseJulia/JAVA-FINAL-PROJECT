package com.restaurant.reservation_api.dto.request;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.time.LocalDate;

@Data
public class CreateReservationRequest {
    @NotNull
    private Long customerId;

    @NotNull
    private Long restaurantId;

    @NotNull
    private LocalDate date;

    @NotNull
    private Long timeSlotId;

    @Min(1)
    private Integer numberOfGuests;
}