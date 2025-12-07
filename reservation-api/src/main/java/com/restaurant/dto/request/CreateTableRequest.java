package com.restaurant.dto.request;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

public class CreateTableRequest {
    
    // Validation message constants
    public static final String ERROR_TABLE_NUMBER_REQUIRED = "Table number is required";
    public static final String ERROR_CAPACITY_REQUIRED = "Capacity is required";
    public static final String ERROR_CAPACITY_MIN_VALUE = "Capacity must be at least 1";
    public static final String ERROR_CAPACITY_MAX_VALUE = "Capacity cannot exceed 20";
    
    // Validation value constants
    public static final int MIN_CAPACITY = 1;
    public static final int MAX_CAPACITY = 20;
    
    @NotNull(message = ERROR_TABLE_NUMBER_REQUIRED)
    private Integer tableNumber;
    
    @NotNull(message = ERROR_CAPACITY_REQUIRED)
    @Min(value = MIN_CAPACITY, message = ERROR_CAPACITY_MIN_VALUE)
    @Max(value = MAX_CAPACITY, message = ERROR_CAPACITY_MAX_VALUE)
    private Integer capacity;
    
    public CreateTableRequest() {
    }
    
    public CreateTableRequest(Integer tableNumber, Integer capacity) {
        this.tableNumber = tableNumber;
        this.capacity = capacity;
    }
    
    // Getters and Setters
    public Integer getTableNumber() {
        return tableNumber;
    }
    
    public void setTableNumber(Integer tableNumber) {
        this.tableNumber = tableNumber;
    }
    
    public Integer getCapacity() {
        return capacity;
    }
    
    public void setCapacity(Integer capacity) {
        this.capacity = capacity;
    }
}