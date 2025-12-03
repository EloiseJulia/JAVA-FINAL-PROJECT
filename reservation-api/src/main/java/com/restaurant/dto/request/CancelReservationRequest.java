package com.restaurant.dto.request;

import jakarta.validation.constraints.NotNull;

public class CancelReservationRequest {

    @NotNull(message = "Reservation ID is required")
    private Long reservationId;

    private String reason;

    // Default Constructor
    public CancelReservationRequest() {
    }

    public CancelReservationRequest(Long reservationId, String reason) {
        this.reservationId = reservationId;
        this.reason = reason;
    }

    // Getters and Setters
    public Long getReservationId() {
        return reservationId;
    }

    public void setReservationId(Long reservationId) {
        this.reservationId = reservationId;
    }

    public String getReason() {
        return reason;
    }

    public void setReason(String reason) {
        this.reason = reason;
    }
}