package com.restaurant.reservationapi.dto.request;

import jakarta.validation.constraints.Future;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Max;
import java.time.LocalDateTime;

import static com.restaurant.reservationapi.config.AppConstraints.*;

public class CreateReservationRequest {

    @NotNull(message = "Customer ID cannot be null")
    private Long customerId;

    @NotNull(message = "Table ID cannot be null")
    private Long tableId;

    @NotNull(message = "Reservation time cannot be null")
    @Future(message = "Reservation time must be in the future")
    private LocalDateTime reservationTime;

    @NotNull(message = "Number of guests cannot be null")
    @Min(value = MIN_GUESTS, message = "Number of guests must be at least " + MIN_GUESTS)
    @Max(value = MAX_GUESTS, message = "Number of guests cannot exceed " + MAX_GUESTS)
    private Integer numberOfGuests;

    public Long getCustomerId() { return customerId; }
    public void setCustomerId(Long customerId) { this.customerId = customerId; }

    public Long getTableId() { return tableId; }
    public void setTableId(Long tableId) { this.tableId = tableId; }

    public LocalDateTime getReservationTime() { return reservationTime; }
    public void setReservationTime(LocalDateTime reservationTime) { this.reservationTime = reservationTime; }

    public Integer getNumberOfGuests() { return numberOfGuests; }
    public void setNumberOfGuests(Integer numberOfGuests) { this.numberOfGuests = numberOfGuests; }
}
