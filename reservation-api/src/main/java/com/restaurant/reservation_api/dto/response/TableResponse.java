package com.restaurant.reservation_api.dto.response;

public class TableResponse {
    
    private Long id;
    private Integer tableNumber;
    private Integer capacity;
    private String status;
    private Long restaurantId;
    private String restaurantName;
    
    public TableResponse() {}
    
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

    public String getStatus() { 
        return status; 
    }

    public Long getRestaurantId() {
        return restaurantId; 
    }

    public String getRestaurantName() {
        return restaurantName; 
    }

    // Setters
    public void setId(Long id) { 
        this.id = id; 
    }

    public void setTableNumber(Integer tableNumber) { 
        this.tableNumber = tableNumber; 
    }

    public void setCapacity(Integer capacity) { 
        this.capacity = capacity; 
    }

    public void setStatus(String status) { 
        this.status = status; 
    }

    public void setRestaurantId(Long restaurantId) {    // 新增 setter
        this.restaurantId = restaurantId; 
    }

    public void setRestaurantName(String restaurantName) { 
        this.restaurantName = restaurantName; 
    }

    // Builder pattern
    public static Builder builder() {
        return new Builder();
    }
    
    public static class Builder {
        private Long id;
        private Integer tableNumber;
        private Integer capacity;
        private String status;
        private Long restaurantId;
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
        
        public Builder status(String status) {
            this.status = status;
            return this;
        }
        
        public Builder restaurantId(Long restaurantId) {    // 新增方法
            this.restaurantId = restaurantId;
            return this;
        }

        public Builder restaurantName(String restaurantName) {
            this.restaurantName = restaurantName;
            return this;
        }
        
        public TableResponse build() {
            TableResponse response = new TableResponse();
            response.id = id;
            response.tableNumber = tableNumber;
            response.capacity = capacity;
            response.status = status;
            response.restaurantId = restaurantId;
            response.restaurantName = restaurantName;
            return response;
        }
    }
}