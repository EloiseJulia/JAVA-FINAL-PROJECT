package com.restaurant.dto.response;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

/**
 * DTO for availability response showing available time slots.
 */
public class AvailabilityResponse {

    private Long restaurantId;
    private String restaurantName;
    private LocalDate date;
    private List<TimeSlotAvailability> availableSlots;

    // Getters and Setters
    public Long getRestaurantId() {
        return restaurantId;
    }

    public void setRestaurantId(Long restaurantId) {
        this.restaurantId = restaurantId;
    }

    public String getRestaurantName() {
        return restaurantName;
    }

    public void setRestaurantName(String restaurantName) {
        this.restaurantName = restaurantName;
    }

    public LocalDate getDate() {
        return date;
    }

    public void setDate(LocalDate date) {
        this.date = date;
    }

    public List<TimeSlotAvailability> getAvailableSlots() {
        return availableSlots;
    }

    public void setAvailableSlots(List<TimeSlotAvailability> availableSlots) {
        this.availableSlots = availableSlots;
    }

    /**
     * Inner class representing a time slot and available tables.
     */
    public static class TimeSlotAvailability {
        
        private LocalTime startTime;
        private LocalTime endTime;
        private List<TableResponse> availableTables;

        public TimeSlotAvailability() {
        }

        public TimeSlotAvailability(LocalTime startTime, LocalTime endTime, List<TableResponse> availableTables) {
            this.startTime = startTime;
            this.endTime = endTime;
            this.availableTables = availableTables;
        }

        public LocalTime getStartTime() {
            return startTime;
        }

        public void setStartTime(LocalTime startTime) {
            this.startTime = startTime;
        }

        public LocalTime getEndTime() {
            return endTime;
        }

        public void setEndTime(LocalTime endTime) {
            this.endTime = endTime;
        }

        public List<TableResponse> getAvailableTables() {
            return availableTables;
        }

        public void setAvailableTables(List<TableResponse> availableTables) {
            this.availableTables = availableTables;
        }
    }
}
