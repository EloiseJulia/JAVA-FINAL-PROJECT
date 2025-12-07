package com.resturant.reservation_api.dto.response;

import com.resturant.reservation_api.model.enums.TableStatus;

// Table response
public class TableResponse {
    
    private Long id;
    private int tableNumber;
    private int capacity;
    private TableStatus status;
    private Long restaurantId;
    private String restaurantName;
    
    // Constructors
    
    public TableResponse() {
    }
    
    public TableResponse(Long id, int tableNumber, int capacity, TableStatus status,
                        Long restaurantId, String restaurantName) {
        this.id = id;
        this.tableNumber = tableNumber;
        this.capacity = capacity;
        this.status = status;
        this.restaurantId = restaurantId;
        this.restaurantName = restaurantName;
    }
    
    // Getters and Setters
    
    public Long getId() {
        return id;
    }
    
    public void setId(Long id) {
        this.id = id;
    }
    
    public int getTableNumber() {
        return tableNumber;
    }
    
    public void setTableNumber(int tableNumber) {
        this.tableNumber = tableNumber;
    }
    
    public int getCapacity() {
        return capacity;
    }
    
    public void setCapacity(int capacity) {
        this.capacity = capacity;
    }
    
    public TableStatus getStatus() {
        return status;
    }
    
    public void setStatus(TableStatus status) {
        this.status = status;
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
}
