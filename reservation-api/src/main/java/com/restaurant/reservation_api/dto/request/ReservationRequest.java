package com.restaurant.reservation_api.dto.request;

import java.time.LocalDate;
import java.time.LocalTime;

import jakarta.validation.constraints.Future;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class ReservationRequest {

    @NotNull(message = "customerId is required") 
    private Long customerId;
    
    @NotNull(message = "restaurantId is required")
    private Long restaurantId;

    @Future(message = "date must be in the future") 
    @NotNull(message = "date is required")
    private LocalDate date;

    @NotNull(message = "time is required")
    private LocalTime time;

    @Min(value = 1, message = "guestCount must be greater than 0") 
    private Integer guestCount;
}

