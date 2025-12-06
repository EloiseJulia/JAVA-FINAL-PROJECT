package com.restaurant.reservation_api.dto.response;

import java.util.List;

public class AvailabilityResponse {
    
    private Long restaurantId;
    private String restaurantName;
    private String date;
    private Integer partySize;
    private List<TimeSlot> availableTimeSlots;
    
    public AvailabilityResponse() {}
    
    public AvailabilityResponse(Long restaurantId, String restaurantName, String date,
                               Integer partySize, List<TimeSlot> availableTimeSlots) {
        this.restaurantId = restaurantId;
        this.restaurantName = restaurantName;
        this.date = date;
        this.partySize = partySize;
        this.availableTimeSlots = availableTimeSlots;
    }
    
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
    
    public String getDate() {
        return date;
    }
    
    public void setDate(String date) {
        this.date = date;
    }
    
    public Integer getPartySize() {
        return partySize;
    }
    
    public void setPartySize(Integer partySize) {
        this.partySize = partySize;
    }
    
    public List<TimeSlot> getAvailableTimeSlots() {
        return availableTimeSlots;
    }
    
    public void setAvailableTimeSlots(List<TimeSlot> availableTimeSlots) {
        this.availableTimeSlots = availableTimeSlots;
    }
    
    public static class TimeSlot {
        private String startTime;
        private String endTime;
        private List<AvailableTable> availableTables;
        
        public TimeSlot() {}
        
        public TimeSlot(String startTime, String endTime, List<AvailableTable> availableTables) {
            this.startTime = startTime;
            this.endTime = endTime;
            this.availableTables = availableTables;
        }
        
        public String getStartTime() {
            return startTime;
        }
        
        public void setStartTime(String startTime) {
            this.startTime = startTime;
        }
        
        public String getEndTime() {
            return endTime;
        }
        
        public void setEndTime(String endTime) {
            this.endTime = endTime;
        }
        
        public List<AvailableTable> getAvailableTables() {
            return availableTables;
        }
        
        public void setAvailableTables(List<AvailableTable> availableTables) {
            this.availableTables = availableTables;
        }
    }
    
    public static class AvailableTable {
        private Long tableId;
        private String tableNumber;
        private Integer capacity;
        
        public AvailableTable() {}
        
        public AvailableTable(Long tableId, String tableNumber, Integer capacity) {
            this.tableId = tableId;
            this.tableNumber = tableNumber;
            this.capacity = capacity;
        }
        
        public Long getTableId() {
            return tableId;
        }
        
        public void setTableId(Long tableId) {
            this.tableId = tableId;
        }
        
        public String getTableNumber() {
            return tableNumber;
        }
        
        public void setTableNumber(String tableNumber) {
            this.tableNumber = tableNumber;
        }
        
        public Integer getCapacity() {
            return capacity;
        }
        
        public void setCapacity(Integer capacity) {
            this.capacity = capacity;
        }
    }
}