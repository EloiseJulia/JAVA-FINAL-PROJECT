package com.restaurant.restaurant_api.dto.request.reservation;

import jakarta.validation.constraints.NotNull;

import java.time.LocalDateTime;

public class UpdateReservationRequest {

    @NotNull(message = "Reservation ID cannot be null")
    private Long id;

    @NotNull(message = "Reservation time cannot be null")
    private LocalDateTime reservationTime;

    // Getters and Setters
    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public LocalDateTime getReservationTime() {
        return reservationTime;
    }

    public void setReservationTime(LocalDateTime reservationTime) {
        this.reservationTime = reservationTime;
    }
}
