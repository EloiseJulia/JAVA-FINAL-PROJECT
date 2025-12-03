package com.restaurant.reservation_api.dto.request;

import com.restaurant.reservation_api.model.ReservationStatus;
import jakarta.validation.constraints.NotNull;

public class UpdateReservationStatusRequest {

    @NotNull(message = "Status is required")
    private ReservationStatus status;

    public ReservationStatus getStatus() {
        return status;
    }

    public void setStatus(ReservationStatus status) {
        this.status = status;
    }
}
