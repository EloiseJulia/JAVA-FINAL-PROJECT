package com.example.reservation_api.dto.request;

import java.time.LocalDateTime;

import com.fasterxml.jackson.annotation.JsonFormat;

import jakarta.validation.constraints.Future;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class CreateReservationRequest {
    
    @NotNull(message = "Customer ID is required")
    private Long customerId;
    
    @NotNull(message = "Restaurant ID is required")
    private Long restaurantId;
    
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm")
    @Future(message = "Reservation time must be in the future")
    @NotNull(message = "Reservation time is required")
    private LocalDateTime reservationTime;
    
    @Min(value = 1, message = "Number of guests must be at least 1")
    @Max(value = 10, message = "Maximum 10 guests allowed per reservation")
    @NotNull(message = "Number of guests is required")
    private Integer numberOfGuests;
}