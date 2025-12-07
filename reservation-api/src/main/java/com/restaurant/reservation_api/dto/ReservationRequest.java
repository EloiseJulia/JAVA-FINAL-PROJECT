package com.restaurant.reservation_api.dto;

import java.time.LocalDateTime;

import jakarta.validation.constraints.Future;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

public class ReservationRequest {

    @NotNull(message = "Table ID is mandatory")
    private Long tableId;

    @NotNull(message = "Customer ID is mandatory")
    private Long customerId;

    @NotNull(message = "Number of guests is mandatory")
    @Min(value = 1, message = "At least one guest is required")
    private Integer guests;

    @NotNull(message = "Reservation time is mandatory")
    @Future(message = "Reservation time must be in the future")
    private LocalDateTime reservationTime;

    // Getters and Setters

    public Long getTableId() {
        return tableId;
    }

    public void setTableId(Long tableId) {
        this.tableId = tableId;
    }

    public Long getCustomerId() {
        return customerId;
    }

    public void setCustomerId(Long customerId) {
        this.customerId = customerId;
    }

    public Integer getGuests() {
        return guests;
    }

    public void setGuests(Integer guests) {
        this.guests = guests;
    }

    public LocalDateTime getReservationTime() {
        return reservationTime;
    }

    public void setReservationTime(LocalDateTime reservationTime) {
        this.reservationTime = reservationTime;
    }
}