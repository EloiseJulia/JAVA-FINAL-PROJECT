package com.restaurant.dto.response;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

public class AvailabilityResponse {

    private Long restaurantId;
    private String restaurantName;
    private LocalDate date;
    private List<TimeSlotAvailability> timeSlots;

    public AvailabilityResponse() {
    }

    public AvailabilityResponse(Long restaurantId, String restaurantName, 
                                LocalDate date, List<TimeSlotAvailability> timeSlots) {
        this.restaurantId = restaurantId;
        this.restaurantName = restaurantName;
        this.date = date;
        this.timeSlots = timeSlots;
    }

    public Long getRestaurantId() {
        return restaurantId;
    }

    public String getRestaurantName() {
        return restaurantName;
    }

    public LocalDate getDate() {
        return date;
    }

    public List<TimeSlotAvailability> getTimeSlots() {
        return timeSlots;
    }

    public static class TimeSlotAvailability {
        private LocalTime timeSlot;
        private List<TableResponse> availableTables;

        public TimeSlotAvailability() {
        }

        public TimeSlotAvailability(LocalTime timeSlot, List<TableResponse> availableTables) {
            this.timeSlot = timeSlot;
            this.availableTables = availableTables;
        }

        public LocalTime getTimeSlot() {
            return timeSlot;
        }

        public List<TableResponse> getAvailableTables() {
            return availableTables;
        }
    }
}
