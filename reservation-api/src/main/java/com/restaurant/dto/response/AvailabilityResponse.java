package com.restaurant.dto.response;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

public class AvailabilityResponse {
    private final Long restaurantId;
    private final LocalDate date;
    private final List<TimeSlot> availableSlots;

    public AvailabilityResponse(Long restaurantId, LocalDate date, List<TimeSlot> availableSlots) {
        this.restaurantId = restaurantId;
        this.date = date;
        this.availableSlots = availableSlots;
    }

    public Long getRestaurantId() {
        return restaurantId;
    }

    public LocalDate getDate() {
        return date;
    }

    public List<TimeSlot> getAvailableSlots() {
        return availableSlots;
    }

    public static class TimeSlot {
        private final LocalTime time;
        private final boolean available;

        public TimeSlot(LocalTime time, boolean available) {
            this.time = time;
            this.available = available;
        }

        public LocalTime getTime() {
            return time;
        }

        public boolean isAvailable() {
            return available;
        }
    }
}