package com.restaurant.restaurant_api.dto.request.restaurant;

import jakarta.validation.constraints.Pattern;

public class UpdateRestaurantRequest {
    private String name;
    private String address;

    @Pattern(regexp = "^\\+?[0-9\\s-]{10,}$", message = "Invalid phone number format")
    private String phoneNumber;

    @Pattern(regexp = "^[A-Za-z0-9+_.-]+@(.+)$", message = "Invalid email format")
    private String email;

    private String description;
    private String cuisineType;
    private OperatingHoursRequest operatingHours;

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

    public String getPhoneNumber() {
        return phoneNumber;
    }

    public void setPhoneNumber(String phoneNumber) {
        this.phoneNumber = phoneNumber;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public String getCuisineType() {
        return cuisineType;
    }

    public void setCuisineType(String cuisineType) {
        this.cuisineType = cuisineType;
    }

    public OperatingHoursRequest getOperatingHours() {
        return operatingHours;
    }

    public void setOperatingHours(OperatingHoursRequest operatingHours) {
        this.operatingHours = operatingHours;
    }
}