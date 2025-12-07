package com.restaurant.restaurant_api.dto.request.restaurant;

import jakarta.validation.constraints.NotNull;
import java.time.LocalTime;
import java.util.Set;

public class OperatingHoursRequest {
    @NotNull(message = "Opening time is required")
    private LocalTime openingTime;

    @NotNull(message = "Closing time is required")
    private LocalTime closingTime;

    @NotNull(message = "Days open are required")
    private Set<String> daysOpen; // e.g., ["MONDAY", "TUESDAY", ...]

    public OperatingHoursRequest() {
    }

    public OperatingHoursRequest(LocalTime openingTime, LocalTime closingTime, Set<String> daysOpen) {
        this.openingTime = openingTime;
        this.closingTime = closingTime;
        this.daysOpen = daysOpen;
    }

    public LocalTime getOpeningTime() {
        return openingTime;
    }

    public void setOpeningTime(LocalTime openingTime) {
        this.openingTime = openingTime;
    }

    public LocalTime getClosingTime() {
        return closingTime;
    }

    public void setClosingTime(LocalTime closingTime) {
        this.closingTime = closingTime;
    }

    public Set<String> getDaysOpen() {
        return daysOpen;
    }

    public void setDaysOpen(Set<String> daysOpen) {
        this.daysOpen = daysOpen;
    }
}