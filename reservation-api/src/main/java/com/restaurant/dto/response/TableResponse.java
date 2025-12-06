package com.restaurant.dto.response;

import com.restaurant.model.RestaurantTable;

/**
 * DTO for table response.
 */
public class TableResponse {

    private Long id;
    private String tableNumber;
    private Integer capacity;
    private Long restaurantId;
    private String restaurantName;

    // Static factory method
    public static TableResponse fromEntity(RestaurantTable table) {
        TableResponse response = new TableResponse();
        response.setId(table.getId());
        response.setTableNumber(table.getTableNumber());
        response.setCapacity(table.getCapacity());
        
        if (table.getRestaurant() != null) {
            response.setRestaurantId(table.getRestaurant().getId());
            response.setRestaurantName(table.getRestaurant().getName());
        }
        
        return response;
    }

    // Getters and Setters
    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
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
