package com.restaurant.restaurant_api.dto.request.restaurant;

import jakarta.validation.constraints.NotEmpty;

public class UpdateRestaurantRequest {

    private Long id;

    @NotEmpty(message = "Restaurant name cannot be empty")
    private String name;

    @NotEmpty(message = "Restaurant address cannot be empty")
    private String address;

    // Getters and Setters
    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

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
