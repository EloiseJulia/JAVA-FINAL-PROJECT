package com.restaurant.reservation_api.dto;

import java.time.LocalDate;
import java.time.LocalTime;

import com.fasterxml.jackson.annotation.JsonFormat;

import jakarta.validation.constraints.Future;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public class AddReservationRequest {

    @NotNull(message = "Reserved date is required")
    @Future(message = "Reservation date must be in the future")
    private LocalDate reservedDate;

    @NotNull(message = "Reserved time is required")
    @JsonFormat(pattern = "HH:mm:ss")
    private LocalTime reservedTime;

    @NotNull(message = "Duration minutes is required")
    @Min(value = 30, message = "Minimum duration is 30 minutes")
    @Max(value = 120, message = "Maximum duration is 2 hours")
    private Integer durationMinutes;

    @NotNull(message = "Number of guests is required")
    @Min(value = 0, message = "Number of guests must be positive")
    @Max(value = 20, message = "WOW what a big table!")
    private Integer numberOfGuests;

    @NotBlank(message = "Status is required")
    @Size(max = 20, message = "Status must less than 20 characters")
    private String status; // CONFIRMED CANCELLED COMPLETED

    @NotNull(message = "Customer id is required")
    private Long customer_id;

    @NotNull(message = "Restaurant id is required")
    private Long restaurant_id;

    @NotNull(message = "Table id is required")
    private Long table_id;

    public AddReservationRequest() {

    }

    public AddReservationRequest(
            LocalDate reservedDate,
            LocalTime reservedTime,
            Integer durationMinutes,
            Integer numberOfGuests,
            String status,
            Long customer_id,
            Long restaurant_id,
            Long table_id) {
        this.reservedDate = reservedDate;
        this.reservedTime = reservedTime;
        this.durationMinutes = durationMinutes;
        this.numberOfGuests = numberOfGuests;
        this.status = status;
        this.customer_id = customer_id;
        this.restaurant_id = restaurant_id;
        this.table_id = table_id;
    }

    public LocalDate getReservedDate() {
        return reservedDate;
    }

    public void setReservedDate(LocalDate reservedDate) {
        this.reservedDate = reservedDate;
    }

    public LocalTime getReservedTime() {
        return reservedTime;
    }

    public void setReservedTime(LocalTime reservedTime) {
        this.reservedTime = reservedTime;
    }

    public Integer getDurationMinutes() {
        return durationMinutes;
    }

    public void setDurationMinutes(Integer durationMinutes) {
        this.durationMinutes = durationMinutes;
    }

    public Integer getNumberOfGuests() {
        return numberOfGuests;
    }

    public void setNumberOfGuests(Integer numberOfGuests) {
        this.numberOfGuests = numberOfGuests;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public Long getCustomer_id() {
        return customer_id;
    }

    public void setCustomer_id(Long customer_id) {
        this.customer_id = customer_id;
    }

    public Long getRestaurant_id() {
        return restaurant_id;
    }

    public void setRestaurant_id(Long restaurant_id) {
        this.restaurant_id = restaurant_id;
    }

    public Long getTable_id() {
        return table_id;
    }

    public void setTable_id(Long table_id) {
        this.table_id = table_id;
    }
}
