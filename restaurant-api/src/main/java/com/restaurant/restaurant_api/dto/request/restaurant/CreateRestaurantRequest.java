package com.restaurant.restaurant_api.dto.request.restaurant;

import jakarta.validation.constraints.NotEmpty;

public class CreateRestaurantRequest {

    @NotEmpty(message = "Restaurant name cannot be empty")
    private String name;

    @NotEmpty(message = "Restaurant address cannot be empty")
    private String address;

    // Getters and Setters
    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getAddress() {
        return address;
    }

    public void setAddress(String address) {
        this.address = address;
    }
}
