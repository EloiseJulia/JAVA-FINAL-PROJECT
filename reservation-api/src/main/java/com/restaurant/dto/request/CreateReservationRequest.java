package com.restaurant.dto.request;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.databind.annotation.JsonDeserialize;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.FutureOrPresent;

import java.time.LocalDate;
import java.time.LocalTime;

public class CreateReservationRequest {
    @NotNull
    @Min(1)
    public Long restaurantId;
    @NotNull
    @Min(1)
    public Long tableId;
    @NotNull
    @Min(1)
    public Long customerId;
    @NotNull
    @JsonFormat(pattern = "yyyy-MM-dd")
    @FutureOrPresent
    public LocalDate date;
    @NotNull
    @JsonFormat(pattern = "HH:mm:ss")
    @JsonDeserialize(using = FlexibleLocalTimeDeserializer.class)
    public LocalTime time;
    @Min(1)
    public int numGuests;
    // optional duration override
    @Min(1)
    public Integer durationMinutes;
}
