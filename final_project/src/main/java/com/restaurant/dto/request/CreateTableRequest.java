package com.restaurant.dto.request;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

public class CreateTableRequest {
    @NotNull(message = "Number is required")
    private Integer number;

    @Min(value = 1, message = "Capacity must be at least 1")
    private Integer capacity;

    // Constructors
    public CreateTableRequest() {}

    public CreateTableRequest(Integer number, Integer capacity) {
        this.number = number;
        this.capacity = capacity;
    }

    // Getters/Setters
    public Integer getNumber() { return number; }
    public void setNumber(Integer number) { this.number = number; }
    public Integer getCapacity() { return capacity; }
    public void setCapacity(Integer capacity) { this.capacity = capacity; }
}