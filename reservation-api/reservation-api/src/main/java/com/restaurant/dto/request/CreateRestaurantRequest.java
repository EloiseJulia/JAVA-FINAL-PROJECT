package com.restaurant.dto.request;

import com.restaurant.model.restaurant.Address;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public class CreateRestaurantRequest {
    @NotBlank(message = "Restaurant Name cannot be empty.")
    private String name;

    @NotNull(message = "The address cannnot be empty")
    private Address address;

    private String phone;

    @NotNull(message = "Opening time cannot be empty.")
    private String openingTime;

    @NotNull(message = "Closing time cannot be empty")
    private String closingTime;

    public CreateRestaurantRequest() {
    }

    public CreateRestaurantRequest(String name, Address address, String phone, String openingTime, String closingTime) {
        this.name = name;
        this.address = address;
        this.phone = phone;
        this.openingTime = openingTime;
        this.closingTime = closingTime;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public Address getAddress() {
        return address;
    }

    public void setAddress(Address address) {
        this.address = address;
    }

    public String getPhone() {
        return phone;
    }

    public void setPhone(String phone) {
        this.phone = phone;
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