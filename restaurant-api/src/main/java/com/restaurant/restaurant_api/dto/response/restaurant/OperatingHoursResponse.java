package com.restaurant.restaurant_api.dto.response.restaurant;

import java.time.LocalTime;

public class OperatingHoursResponse {

    private LocalTime openingTime;
    private LocalTime closingTime;

    public OperatingHoursResponse(LocalTime openingTime, LocalTime closingTime) {
        this.openingTime = openingTime;
        this.closingTime = closingTime;
    }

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
