package com.restaurant.reservation_api.dto.response;

import java.time.LocalDate;
import java.time.LocalTime;


public class ReservationResponse {
    
    private Long id;
    private LocalDate date;
    private LocalTime time;
    private Integer numberOfGuests;
    private String status;
    private Long customerId;
    private String customerName;
    private Long restaurantId;
    private String restaurantName;
    private Long tableId;
    private Integer tableNumber;
    private Integer tableCapacity;
    
    public ReservationResponse() {}
    
    public ReservationResponse(Long id, LocalDate date, LocalTime time, 
                              Integer numberOfGuests, String status,
                              Long customerId, String customerName,
                              Long restaurantId, String restaurantName,
                              Long tableId, Integer tableNumber, Integer tableCapacity) {
        this.id = id;
        this.date = date;
        this.time = time;
        this.numberOfGuests = numberOfGuests;
        this.status = status;
        this.customerId = customerId;
        this.customerName = customerName;
        this.restaurantId = restaurantId;
        this.restaurantName = restaurantName;
        this.tableId = tableId;
        this.tableNumber = tableNumber;
        this.tableCapacity = tableCapacity;
    }
    
    // Getters
    public Long getId() { 
        return id; 
    }
    
    public LocalDate getDate() { 
        return date; 
    }
    
    public LocalTime getTime() { 
        return time; 
    }
    
    public Integer getNumberOfGuests() { 
        return numberOfGuests; 
    }
    
    public String getStatus() { 
        return status; 
    }
    
    public Long getCustomerId() { 
        return customerId; 
    }
    
    public String getCustomerName() {
        return customerName; 
    }
    
    public Long getRestaurantId() { 
        return restaurantId; 
    }
    
    public String getRestaurantName() { 
        return restaurantName; 
    }
    
    public Long getTableId() { 
        return tableId; 
    }
    
    public Integer getTableNumber() { 
        return tableNumber; 
    }
    
    public Integer getTableCapacity() { 
        return tableCapacity; 
    }
    
    // Setters
    public void setId(Long id) { 
        this.id = id; 
    }

    public void setDate(LocalDate date) { 
        this.date = date; 
    }

    public void setTime(LocalTime time) { 
        this.time = time; 
    }

    public void setNumberOfGuests(Integer numberOfGuests) { 
        this.numberOfGuests = numberOfGuests; 
    }

    public void setStatus(String status) { 
        this.status = status; 
    }

    public void setCustomerId(Long customerId) { 
        this.customerId = customerId; 
    }

    public void setCustomerName(String customerName) { 
        this.customerName = customerName; 
    }

    public void setRestaurantId(Long restaurantId) { 
        this.restaurantId = restaurantId; 
    }

    public void setRestaurantName(String restaurantName) { 
        this.restaurantName = restaurantName; 
    }

    public void setTableId(Long tableId) { 
        this.tableId = tableId; 
    }

    public void setTableNumber(Integer tableNumber) { 
        this.tableNumber = tableNumber; 
    }

    public void setTableCapacity(Integer tableCapacity) { 
        this.tableCapacity = tableCapacity; 
    }

    // Builder pattern for better readability
    public static Builder builder() {
        return new Builder();
    }
    
    public static class Builder {
        private Long id;
        private LocalDate date;
        private LocalTime time;
        private Integer numberOfGuests;
        private String status;
        private Long customerId;
        private String customerName;
        private Long restaurantId;
        private String restaurantName;
        private Long tableId;
        private Integer tableNumber;
        private Integer tableCapacity;
        
        public Builder id(Long id) {
            this.id = id;
            return this;
        }
        
        public Builder date(LocalDate date) {
            this.date = date;
            return this;
        }
        
        public Builder time(LocalTime time) {
            this.time = time;
            return this;
        }
        
        public Builder numberOfGuests(Integer numberOfGuests) {
            this.numberOfGuests = numberOfGuests;
            return this;
        }
        
        public Builder status(String status) {
            this.status = status;
            return this;
        }
        
        public Builder customerId(Long customerId) {
            this.customerId = customerId;
            return this;
        }
        
        public Builder customerName(String customerName) {
            this.customerName = customerName;
            return this;
        }
        
        public Builder restaurantId(Long restaurantId) {
            this.restaurantId = restaurantId;
            return this;
        }
        
        public Builder restaurantName(String restaurantName) {
            this.restaurantName = restaurantName;
            return this;
        }
        
        public Builder tableId(Long tableId) {
            this.tableId = tableId;
            return this;
        }
        
        public Builder tableNumber(Integer tableNumber) {
            this.tableNumber = tableNumber;
            return this;
        }
        
        public Builder tableCapacity(Integer tableCapacity) {
            this.tableCapacity = tableCapacity;
            return this;
        }
        
        public ReservationResponse build() {
            return new ReservationResponse(id, date, time, numberOfGuests, status,
                                          customerId, customerName, restaurantId,
                                          restaurantName, tableId, tableNumber,
                                          tableCapacity);
        }
    }
}