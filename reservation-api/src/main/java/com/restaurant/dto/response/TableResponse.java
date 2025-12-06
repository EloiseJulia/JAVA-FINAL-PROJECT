package com.restaurant.dto.response;

public class TableResponse {
    private final Long id;
    private final Integer tableNumber;
    private final Integer capacity;
    private final String restaurantName;
    
    private TableResponse(Builder builder) {
        this.id = builder.id;
        this.tableNumber = builder.tableNumber;
        this.capacity = builder.capacity;
        this.restaurantName = builder.restaurantName;
    }
    
    // Getters
    public Long getId() {
        return id;
    }
    
    public Integer getTableNumber() {
        return tableNumber;
    }
    
    public Integer getCapacity() {
        return capacity;
    }
    
    public String getRestaurantName() {
        return restaurantName;
    }
    
    // Builder
    public static class Builder {
        private Long id;
        private Integer tableNumber;
        private Integer capacity;
        private String restaurantName;
        
        public Builder id(Long id) {
            this.id = id;
            return this;
        }
        
        public Builder tableNumber(Integer tableNumber) {
            this.tableNumber = tableNumber;
            return this;
        }
        
        public Builder capacity(Integer capacity) {
            this.capacity = capacity;
            return this;
        }
        
        public Builder restaurantName(String restaurantName) {
            this.restaurantName = restaurantName;
            return this;
        }
        
        public TableResponse build() {
            return new TableResponse(this);
        }
    }
    
    public static Builder builder() {
        return new Builder();
    }
}