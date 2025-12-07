package com.restaurant.reservation_api.dto.request;

import com.restaurant.reservation_api.util.Constants;
import jakarta.validation.constraints.*;

public class CreateTableRequest {
    
    @NotBlank(message = "Table number is required")
    @Size(min = Constants.MIN_TABLE_NUMBER_LENGTH, 
          max = Constants.MAX_TABLE_NUMBER_LENGTH,
          message = "Table number must be between \" + Constants.MIN_TABLE_NUMBER_LENGTH + \" and \" + Constants.MAX_TABLE_NUMBER_LENGTH + \" characters")
    private String tableNumber;
    
    @NotNull(message = "Capacity is required")
    @Min(value = Constants.MIN_TABLE_CAPACITY, 
        message = "Capacity must be at least " + Constants.MIN_TABLE_CAPACITY)
    @Max(value = Constants.MAX_TABLE_CAPACITY, 
        message = "Capacity cannot exceed " + Constants.MAX_TABLE_CAPACITY)
    private Integer capacity;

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