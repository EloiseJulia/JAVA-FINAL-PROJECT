package com.restaurant.reservationapi.dto.request;

import jakarta.validation.constraints.Future;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import java.time.LocalDateTime;

public class CreateReservationRequest {

    public static final int MIN_GUESTS = 1;

    @NotNull(message = "Customer ID cannot be null")
    private Long customerId;

    @NotNull(message = "Table ID cannot be null")
    private Long tableId;

    @Future(message = "Reservation time must be in the future")
    @NotNull(message = "Reservation time cannot be null")
    private LocalDateTime reservationTime;

    @Min(value = MIN_GUESTS, message = "Number of guests must be at least " + MIN_GUESTS)
    @NotNull(message = "Number of guests cannot be null")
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
