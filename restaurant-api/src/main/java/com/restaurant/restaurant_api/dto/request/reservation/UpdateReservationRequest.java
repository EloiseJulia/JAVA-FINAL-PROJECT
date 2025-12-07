package com.restaurant.restaurant_api.dto.request.reservation;

import jakarta.validation.constraints.Min;
import lombok.Data;

@Data
public class UpdateReservationRequest {
    @Min(value = 1, message = "Number of guests must be at least 1")
    private Integer numberOfGuests;

    private String specialRequests;
}