package com.resturant.reservation_api.dto.response;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

// Availability query response
public class AvailabilityResponse {
    
    private Long restaurantId;
    private String restaurantName;
    private LocalDate date;
    private List<TimeSlotInfo> availableSlots;
    
    // Constructors
    
    public AvailabilityResponse() {
        this.availableSlots = new ArrayList<>();
    }
    
    public AvailabilityResponse(Long restaurantId, String restaurantName, LocalDate date) {
        this.restaurantId = restaurantId;
        this.restaurantName = restaurantName;
        this.date = date;
        this.availableSlots = new ArrayList<>();
    }
    
    public AvailabilityResponse(Long restaurantId, String restaurantName, LocalDate date, List<TimeSlotInfo> availableSlots) {
        this.restaurantId = restaurantId;
        this.restaurantName = restaurantName;
        this.date = date;
        this.availableSlots = availableSlots != null ? new ArrayList<>(availableSlots) : new ArrayList<>();
    }
    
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
    
    public List<TimeSlotInfo> getAvailableSlots() {
        return new ArrayList<>(availableSlots);
    }
    
    public void setAvailableSlots(List<TimeSlotInfo> availableSlots) {
        this.availableSlots = availableSlots != null ? new ArrayList<>(availableSlots) : new ArrayList<>();
    }
    
    public void addTimeSlot(TimeSlotInfo slot) {
        this.availableSlots.add(slot);
    }
    
    // Inner class: Time slot information
    public static class TimeSlotInfo {
        private LocalDateTime startTime;
        private LocalDateTime endTime;
        private int availableTableCount;
        
        public TimeSlotInfo() {
        }
        
        public TimeSlotInfo(LocalDateTime startTime, LocalDateTime endTime, int availableTableCount) {
            this.startTime = startTime;
            this.endTime = endTime;
            this.availableTableCount = availableTableCount;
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
        
        public int getAvailableTableCount() {
            return availableTableCount;
        }
        
        public void setAvailableTableCount(int availableTableCount) {
            this.availableTableCount = availableTableCount;
        }
    }
}
