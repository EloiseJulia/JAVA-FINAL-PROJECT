package com.restaurant.reservation_api.dto.request;

import jakarta.validation.constraints.FutureOrPresent;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.Objects;

public class CreateReservationRequest {

    @NotNull(message = "Customer ID is required")
    private Long customerId;

    @NotNull(message = "Table ID is required")
    private Long tableId;

    @NotNull(message = "Date is required")
    @FutureOrPresent(message = "Reservation date must be in the future or today")
    private LocalDate date;

    @NotNull(message = "Time is required")
    private LocalTime time;

    @NotNull(message = "Number of guests is required")
    @Positive(message = "Number of guests must be positive")
    private Integer numGuests;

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

    public LocalDate getDate() {
        return date;
    }

    public void setDate(LocalDate date) {
        this.date = date;
    }

    public LocalTime getTime() {
        return time;
    }

    public void setTime(LocalTime time) {
        this.time = time;
    }

    public Integer getNumGuests() {
        return numGuests;
    }

    public void setNumGuests(Integer numGuests) {
        this.numGuests = numGuests;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o)
            return true;
        if (o == null || getClass() != o.getClass())
            return false;
        CreateReservationRequest that = (CreateReservationRequest) o;
        return Objects.equals(customerId, that.customerId) &&
                Objects.equals(tableId, that.tableId) &&
                Objects.equals(date, that.date) &&
                Objects.equals(time, that.time) &&
                Objects.equals(numGuests, that.numGuests);
    }

    @Override
    public int hashCode() {
        return Objects.hash(customerId, tableId, date, time, numGuests);
    }

    @Override
    public String toString() {
        return "CreateReservationRequest{" +
                "customerId=" + customerId +
                ", tableId=" + tableId +
                ", date=" + date +
                ", time=" + time +
                ", numGuests=" + numGuests +
                '}';
    }
}