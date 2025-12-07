package com.restaurant.restaurant_api.dto.request.restaurant;

import java.time.LocalTime;

public class OperatingHoursRequest {

    private LocalTime openingTime;
    private LocalTime closingTime;

    // Getters and Setters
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
}
