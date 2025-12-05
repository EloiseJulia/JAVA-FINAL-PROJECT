package com.restaurant.dto.request;

import com.fasterxml.jackson.annotation.JsonFormat;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

import java.time.LocalDate;
import java.time.LocalTime;

public class CreateReservationRequest {
    @NotNull
    public Long restaurantId;
    @NotNull
    public Long tableId;
    @NotNull
    public Long customerId;
    @NotNull
    @JsonFormat(pattern = "yyyy-MM-dd")
    public LocalDate date;
    @NotNull
    @JsonFormat(pattern = "HH:mm:ss")
    public LocalTime time;
    @Min(1)
    public int numGuests;
    // optional duration override
    public Integer durationMinutes;
}
