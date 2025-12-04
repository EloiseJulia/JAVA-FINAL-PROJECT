package com.restaurant.reservation_api.dto.request;

import com.fasterxml.jackson.annotation.JsonFormat;
import jakarta.validation.constraints.FutureOrPresent;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import java.time.LocalDate;

public class AvailabilityCheckRequest {

    @NotNull(message = "Restaurant ID is required")
    private Long restaurantId;

    @NotNull(message = "Date is required")
    @FutureOrPresent(message = "Date cannot be in the past")
    @JsonFormat(pattern = "yyyy-MM-dd")
    private LocalDate date;

    @NotNull(message = "Number of guests is required")
    @Min(value = 1, message = "Number of guests must be at least 1")
    private Integer numberOfGuests;

    private Integer durationMinutes; // Optional, default to 2 hours

    // Constructors
    public AvailabilityCheckRequest() {
        this.durationMinutes = 120; // Default 2 hours
    }

    public AvailabilityCheckRequest(Long restaurantId, LocalDate date, Integer numberOfGuests) {
        this();
        this.restaurantId = restaurantId;
        this.date = date;
        this.numberOfGuests = numberOfGuests;
    }

    public AvailabilityCheckRequest(Long restaurantId, LocalDate date, Integer numberOfGuests,
            Integer durationMinutes) {
        this.restaurantId = restaurantId;
        this.date = date;
        this.numberOfGuests = numberOfGuests;
        this.durationMinutes = durationMinutes;
    }

    // Getters and Setters
    public Long getRestaurantId() {
        return restaurantId;
    }

    public void setRestaurantId(Long restaurantId) {
        this.restaurantId = restaurantId;
    }

    public LocalDate getDate() {
        return date;
    }

    public void setDate(LocalDate date) {
        this.date = date;
    }

    public Integer getNumberOfGuests() {
        return numberOfGuests;
    }

    public void setNumberOfGuests(Integer numberOfGuests) {
        this.numberOfGuests = numberOfGuests;
    }

    public Integer getDurationMinutes() {
        return durationMinutes;
    }

    public void setDurationMinutes(Integer durationMinutes) {
        this.durationMinutes = durationMinutes;
    }
}