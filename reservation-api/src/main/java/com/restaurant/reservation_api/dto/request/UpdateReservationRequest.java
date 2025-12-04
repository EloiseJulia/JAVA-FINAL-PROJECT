package com.restaurant.reservation_api.dto.request;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.restaurant.reservation_api.constants.ReservationConstants;
import com.restaurant.reservation_api.model.Reservation;
import jakarta.validation.constraints.Future;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.Size;
import java.time.LocalDateTime;

public class UpdateReservationRequest {

    @Future(message = "Start time must be in the future")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime startTime;

    @Future(message = "End time must be in the future")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime endTime;

    @Min(value = 1, message = "Number of guests must be at least 1")
    private Integer numberOfGuests;

    @Size(max = 500, message = "Special requests cannot exceed 500 characters")
    private String specialRequests;

    private Reservation.Status status;

    // Constructors
    public UpdateReservationRequest() {
    }

    public UpdateReservationRequest(LocalDateTime startTime, LocalDateTime endTime,
            Integer numberOfGuests, String specialRequests, Reservation.Status status) {
        this.startTime = startTime;
        this.endTime = endTime;
        this.numberOfGuests = numberOfGuests;
        this.specialRequests = specialRequests;
        this.status = status;
    }

    // Getters and Setters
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

    public Reservation.Status getStatus() {
        return status;
    }

    public void setStatus(Reservation.Status status) {
        this.status = status;
    }

    // Business validation method
    public boolean isValidDuration() {
        if (startTime == null || endTime == null)
            return true; // Skip if not provided
        long durationMinutes = java.time.Duration.between(startTime, endTime).toMinutes();
        return durationMinutes >= ReservationConstants.MIN_RESERVATION_DURATION_MINUTES
                && durationMinutes <= ReservationConstants.MAX_RESERVATION_DURATION_MINUTES;
    }
}