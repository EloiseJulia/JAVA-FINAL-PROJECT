package com.restaurant.dto;

import jakarta.validation.constraints.*;
import java.time.LocalDateTime;

public class CreateReservationRequest {
    @NotNull(message = "Customer ID is required")
    private Long customerId;
    @NotNull(message = "Table ID is required")
    private Long tableId;
    @NotNull
    @Future(message = "Date must be in future")
    private LocalDateTime reservationTime;
    @Min(value = 1)
    private Integer numberOfGuests;

    public Long getCustomerId() {
        return customerId;
    }

    public void setCustomerId(Long customerId) {
        this.customerId = customerId;
    }

    public Long getTableId() {
        return tableId;
    }

    public void setTableId(Long tableId) {
        this.tableId = tableId;
    }

    public LocalDateTime getReservationTime() {
        return reservationTime;
    }

    public void setReservationTime(LocalDateTime reservationTime) {
        this.reservationTime = reservationTime;
    }

    public Integer getNumberOfGuests() {
        return numberOfGuests;
    }

    public void setNumberOfGuests(Integer numberOfGuests) {
        this.numberOfGuests = numberOfGuests;
    }
}