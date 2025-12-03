package com.restaurant.dto.response;

import java.time.LocalDateTime;
import java.util.List;

public class AvailabilityResponse {
    private Long restaurantId;
    private String restaurantName;
    private LocalDateTime dateTime;
    private Integer guests;
    private List<TableAvailability> availableTables;
    
    // Constructors
    public AvailabilityResponse() {}
    
    public AvailabilityResponse(Long restaurantId, String restaurantName, 
                               LocalDateTime dateTime, Integer guests,
                               List<TableAvailability> availableTables) {
        this.restaurantId = restaurantId;
        this.restaurantName = restaurantName;
        this.dateTime = dateTime;
        this.guests = guests;
        this.availableTables = availableTables;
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
    
    public LocalDateTime getDateTime() { 
        return dateTime; 
    }
    public void setDateTime(LocalDateTime dateTime) { 
        this.dateTime = dateTime; 
    }
    
    public Integer getGuests() { 
        return guests; 
    }
    public void setGuests(Integer guests) { 
        this.guests = guests; 
    }
    
    public List<TableAvailability> getAvailableTables() { 
        return availableTables; 
    }
    public void setAvailableTables(List<TableAvailability> availableTables) { 
        this.availableTables = availableTables; 
    }
    
    // Nested class
    public static class TableAvailability {
        private Long tableId;
        private String tableNumber;
        private Integer capacity;
        
        public TableAvailability() {}
        
        public TableAvailability(Long tableId, String tableNumber, Integer capacity) {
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