package com.restaurant.reservation_api.dto.request;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public class CreateTableRequest {
    
    @NotBlank
    private String tableNumber;
    
    @NotNull
    @Min(1)
    @Max(20)
    private Integer capacity;
    
    @NotNull
    private Long restaurantId;
    
    public CreateTableRequest() {}
    
    public CreateTableRequest(String tableNumber, Integer capacity, Long restaurantId) {
        this.tableNumber = tableNumber;
        this.capacity = capacity;
        this.restaurantId = restaurantId;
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
}