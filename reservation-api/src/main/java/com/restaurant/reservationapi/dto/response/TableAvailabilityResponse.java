package com.restaurant.reservationapi.dto.response;

import java.time.LocalDateTime;
import java.util.List;

public class TableAvailabilityResponse {
    private LocalDateTime timeSlot;
    private List<String> availableTables;

    // Getters/Setters
    public LocalDateTime getTimeSlot() {
        return timeSlot;
    }

    public void setTimeSlot(LocalDateTime timeSlot) {
        this.timeSlot = timeSlot;
    }

    public List<String> getAvailableTables() {
        return availableTables;
    }

    public void setAvailableTables(List<String> availableTables) {
        this.availableTables = availableTables;
    }
}