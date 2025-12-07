package com.restaurant.reservation_api.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern; 
import jakarta.validation.constraints.Size;

public class RestaurantDTO {

    private Long id;

    @NotBlank(message = "Restaurant name is mandatory")
    @Size(max = 100, message = "Name must be less than 100 characters")
    private String name;

    @NotBlank(message = "Address is mandatory")
    private String address;

    @NotBlank(message = "Opening time is mandatory")
    @Pattern(regexp = "^(0[0-9]|1[0-9]|2[0-3]):[0-5][0-9]$", message = "Opening time must be in HH:mm format (e.g., 09:00)")
    private String openingTime;

    @NotBlank(message = "Closing time is mandatory")
    @Pattern(regexp = "^(0[0-9]|1[0-9]|2[0-3]):[0-5][0-9]$", message = "Closing time must be in HH:mm format (e.g., 22:00)")
    private String closingTime;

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

    public String getOpeningTime() {
        return openingTime;
    }

    public void setOpeningTime(String openingTime) {
        this.openingTime = openingTime;
    }

    public String getClosingTime() {
        return closingTime;
    }

    public void setClosingTime(String closingTime) {
        this.closingTime = closingTime;
    }
}