package com.restaurant.reservation_api.dto.request;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.restaurant.reservation_api.constants.ReservationConstants;
import jakarta.validation.constraints.Future;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.time.LocalDateTime;

public class CreateReservationRequest {

    @NotNull(message = "Customer ID is required")
    private Long customerId;

    @NotNull(message = "Restaurant ID is required")
    private Long restaurantId;

    @NotNull(message = "Start time is required")
    @Future(message = "Start time must be in the future")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime startTime;

    @NotNull(message = "End time is required")
    @Future(message = "End time must be in the future")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime endTime;

    @NotNull(message = "Number of guests is required")
    @Min(value = 1, message = "Number of guests must be at least 1")
    private Integer numberOfGuests;

    @Size(max = 500, message = "Special requests cannot exceed 500 characters")
    private String specialRequests;

    // Constructors
    public CreateReservationRequest() {
    }

    public CreateReservationRequest(Long customerId, Long restaurantId, LocalDateTime startTime,
            LocalDateTime endTime, Integer numberOfGuests, String specialRequests) {
        this.customerId = customerId;
        this.restaurantId = restaurantId;
        this.startTime = startTime;
        this.endTime = endTime;
        this.numberOfGuests = numberOfGuests;
        this.specialRequests = specialRequests;
    }

    // Getters and Setters
    public Long getCustomerId() {
        return customerId;
    }

    public void setCustomerId(Long customerId) {
        this.customerId = customerId;
    }

    public Long getRestaurantId() {
        return restaurantId;
    }

    public void setRestaurantId(Long restaurantId) {
        this.restaurantId = restaurantId;
    }

    public LocalDateTime getStartTime() {
        return startTime;
    }

    public void setStartTime(LocalDateTime startTime) {
        this.startTime = startTime;
    }

    public LocalDateTime getEndTime() {
        return endTime;
    }

    public void setEndTime(LocalDateTime endTime) {
        this.endTime = endTime;
    }

    public Integer getNumberOfGuests() {
        return numberOfGuests;
    }

    public void setNumberOfGuests(Integer numberOfGuests) {
        this.numberOfGuests = numberOfGuests;
    }

    public String getSpecialRequests() {
        return specialRequests;
    }

    public void setSpecialRequests(String specialRequests) {
        this.specialRequests = specialRequests;
    }

    // Business validation method
    public boolean isValidDuration() {
        if (startTime == null || endTime == null)
            return false;
        long durationMinutes = java.time.Duration.between(startTime, endTime).toMinutes();
        return durationMinutes >= ReservationConstants.MIN_RESERVATION_DURATION_MINUTES
                && durationMinutes <= ReservationConstants.MAX_RESERVATION_DURATION_MINUTES;
    }

    public boolean isWithinAdvanceBookingWindow() {
        if (startTime == null)
            return false;
        LocalDateTime now = LocalDateTime.now();
        long daysInAdvance = java.time.Duration.between(now, startTime).toDays();
        return daysInAdvance <= ReservationConstants.MAX_ADVANCE_BOOKING_DAYS
                && daysInAdvance * 24 * 60 >= ReservationConstants.MIN_ADVANCE_BOOKING_MINUTES;
    }
}