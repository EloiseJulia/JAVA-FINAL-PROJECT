package com.restaurant.reservation_api.dto.request;

import jakarta.validation.constraints.*;

/**
 * DTO for creating a new restaurant
 */
public class RestaurantRequest {

    @NotBlank(message = "Restaurant name is required")
    private String name;

    @NotBlank(message = "Address is required")
    private String address;

    @NotBlank(message = "Phone number is required")
    @Pattern(regexp = "^[0-9\\-\\+\\s()]+$", message = "Invalid phone number format")
    private String phoneNumber;

    @NotBlank(message = "Opening time is required (format: HH:mm)")
    private String openingTime;

    @NotBlank(message = "Closing time is required (format: HH:mm)")
    private String closingTime;

    // Constructors
    public RestaurantRequest() {
    }

    public RestaurantRequest(String name, String address, String phoneNumber, String openingTime, String closingTime) {
        this.name = name;
        this.address = address;
        this.phoneNumber = phoneNumber;
        this.openingTime = openingTime;
        this.closingTime = closingTime;
    }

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

    public String getPhoneNumber() {
        return phoneNumber;
    }

    public void setPhoneNumber(String phoneNumber) {
        this.phoneNumber = phoneNumber;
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
