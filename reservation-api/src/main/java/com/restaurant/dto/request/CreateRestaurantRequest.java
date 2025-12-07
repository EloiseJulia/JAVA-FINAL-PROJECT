package com.restaurant.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import java.time.LocalTime;

public class CreateRestaurantRequest {
    
    // Validation message constants
    public static final String ERROR_NAME_REQUIRED = "Name is required";
    public static final String ERROR_ADDRESS_REQUIRED = "Address is required";
    public static final String ERROR_PHONE_FORMAT = "Invalid phone number format";
    
    // Pattern constants
    public static final String PHONE_PATTERN = "^\\+?[0-9]{10,15}$";
    
    @NotBlank(message = ERROR_NAME_REQUIRED)
    private String name;
    
    @NotBlank(message = ERROR_ADDRESS_REQUIRED)
    private String address;
    
    @Pattern(regexp = PHONE_PATTERN, message = ERROR_PHONE_FORMAT)
    private String phone;
    
    private LocalTime openingTime;
    
    private LocalTime closingTime;
    
    public CreateRestaurantRequest() {
    }
    
    public CreateRestaurantRequest(String name, String address, String phone, 
                                   LocalTime openingTime, LocalTime closingTime) {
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
    
    public String getAddress() {
        return address;
    }
    
    public void setAddress(String address) {
        this.address = address;
    }
    
    public String getPhone() {
        return phone;
    }
    
    public void setPhone(String phone) {
        this.phone = phone;
    }
    
    public LocalTime getOpeningTime() {
        return openingTime;
    }
    
    public void setOpeningTime(LocalTime openingTime) {
        this.openingTime = openingTime;
    }
    
    public LocalTime getClosingTime() {
        return closingTime;
    }
    
    public void setClosingTime(LocalTime closingTime) {
        this.closingTime = closingTime;
    }
}