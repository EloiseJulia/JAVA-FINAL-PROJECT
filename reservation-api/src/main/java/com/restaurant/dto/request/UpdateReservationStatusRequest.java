package com.restaurant.dto.request;

import com.restaurant.model.ReservationStatus;
import jakarta.validation.constraints.NotNull;

/**
 * DTO for updating reservation status.
 */
public class UpdateReservationStatusRequest {

    @NotNull(message = "Status is required")
    private ReservationStatus status;

    // Getters and Setters
    public ReservationStatus getStatus() {
        return status;
    }

    public void setStatus(ReservationStatus status) {
        this.status = status;
    }
}
