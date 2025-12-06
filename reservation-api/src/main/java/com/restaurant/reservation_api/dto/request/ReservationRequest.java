package com.restaurant.reservation_api.dto.request;

import java.time.LocalDate;
import java.time.LocalTime;

import jakarta.validation.constraints.Future;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import com.restaurant.reservation_api.util.ValidationConstants;

@Data
public class ReservationRequest {

    @NotNull(message = "Customer ID is required") 
    private Long customerId;
    
    @NotNull(message = "Restaurant ID is required")
    private Long restaurantId;

    @Future(message = "Reservation date must be in the future") 
    @NotNull(message = "Reservation date is required")
    private LocalDate date;

    @NotNull(message = "Reservation time is required")
    private LocalTime time;

    @NotNull(message = "Guest count is required")
    @Min(value = ValidationConstants.MIN_GUEST_COUNT, 
         message = "Guest count must be at least " + ValidationConstants.MIN_GUEST_COUNT) 
    private Integer guestCount;
}

