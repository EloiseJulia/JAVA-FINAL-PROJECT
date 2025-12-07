package com.restaurant.dto.request;

import com.restaurant.model.restaurant.Address;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public class UpdateRestaurantRequest {
    @Size(max = 100)
    private String name;
    private Address address;
    @Size(max = 20)
    private String phone;
    @Pattern(regexp = "^\\d{2}:\\d{2}:\\d{2}$")
    private String openingTime;
    @Pattern(regexp = "^\\d{2}:\\d{2}:\\d{2}$")
    private String closingTime;

    // Constructors
    public UpdateRestaurantRequest() {
    }

    public UpdateRestaurantRequest(String name, Address address, String phone, String openingTime, String closingTime) {
        this.name = name;
        this.address = address;
        this.phone = phone;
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