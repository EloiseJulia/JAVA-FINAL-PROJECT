package com.restaurant.dto.request;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

public class CreateReservationRequest {

    @NotNull(message = "Restaurant id is required")
    private Long restaurantId;

    @NotNull(message = "Table id is required")
    private Long tableId;

    @NotNull(message = "Customer id is required")
    private Long customerId;

    @NotNull(message = "Reservation date is required")
    private String reservationDate;

    @NotNull(message = "Start time is required")
    private String startTime;

    @Min(value = 1, message = "Guest count must be at least 1")
    private int guestCount;

    public Long getRestaurantId() {
        return restaurantId;
    }

    public Long getTableId() {
        return tableId;
    }

    public Long getCustomerId() {
        return customerId;
    }

    public String getReservationDate() {
        return reservationDate;
    }

    public String getStartTime() {
        return startTime;
    }

    public int getGuestCount() {
        return guestCount;
    }
}


