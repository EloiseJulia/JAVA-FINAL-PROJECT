package com.restaurant.reservationapi.dto.request;

import jakarta.validation.constraints.Future;
import jakarta.validation.constraints.NotNull;

import java.time.LocalDateTime;

public class AvailabilityRequest {

    @NotNull(message = "Restaurant ID cannot be null")
    private Long restaurantId;

    @Future(message = "Query date must be in the future")
    @NotNull(message = "Query date cannot be null")
    private LocalDateTime date;

    public Long getRestaurantId() {
        return restaurantId;
    }

    public void setRestaurantId(Long restaurantId) {
        this.restaurantId = restaurantId;
    }

    public LocalDateTime getDate() {
        return date;
    }

    public void setDate(LocalDateTime date) {
        this.date = date;
    }
}
