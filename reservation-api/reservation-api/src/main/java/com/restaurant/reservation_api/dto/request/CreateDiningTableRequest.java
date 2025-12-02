package com.restaurant.reservation_api.dto.request;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public class CreateDiningTableRequest {

    @NotBlank(message = "Table name is required")
    @Size(max = 40, message = "Table name must be at most 40 characters")
    private String name;

    @Min(value = 1, message = "Capacity must be at least 1")
    private int capacity;

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public int getCapacity() {
        return capacity;
    }

    public void setCapacity(int capacity) {
        this.capacity = capacity;
    }
}
