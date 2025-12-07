package com.restaurant.restaurant_api.dto.response.restaurant;

import java.time.LocalTime;
import java.util.Set;

public class OperatingHoursResponse {
    private LocalTime openingTime;
    private LocalTime closingTime;
    private Set<String> daysOpen;

    public OperatingHoursResponse() {
    }

    public OperatingHoursResponse(LocalTime openingTime, LocalTime closingTime, Set<String> daysOpen) {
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

    // Builder class
    public static class Builder {
        private LocalTime openingTime;
        private LocalTime closingTime;
        private Set<String> daysOpen;

        public Builder openingTime(LocalTime openingTime) {
            this.openingTime = openingTime;
            return this;
        }

        public Builder closingTime(LocalTime closingTime) {
            this.closingTime = closingTime;
            return this;
        }

        public Builder daysOpen(Set<String> daysOpen) {
            this.daysOpen = daysOpen;
            return this;
        }

        public OperatingHoursResponse build() {
            return new OperatingHoursResponse(openingTime, closingTime, daysOpen);
        }
    }

    public static Builder builder() {
        return new Builder();
    }
}