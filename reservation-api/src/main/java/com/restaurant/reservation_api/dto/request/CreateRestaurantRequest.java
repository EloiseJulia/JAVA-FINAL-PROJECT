package com.restaurant.reservation_api.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.time.LocalTime;

/**
 * DTO for creating a new restaurant.
 * All validation at DTO level, no magic numbers.
 */
public class CreateRestaurantRequest {
    
    private static final int MIN_NAME_LENGTH = 2;
    private static final int MAX_NAME_LENGTH = 100;
    private static final int MIN_ADDRESS_LENGTH = 5;
    private static final int MAX_ADDRESS_LENGTH = 200;
    private static final int MAX_PHONE_LENGTH = 20;
    
    @NotBlank(message = "Restaurant name is required")
    @Size(min = MIN_NAME_LENGTH, max = MAX_NAME_LENGTH, 
          message = "Name must be between {min} and {max} characters")
    private String name;
    
    @NotBlank(message = "Address is required")
    @Size(min = MIN_ADDRESS_LENGTH, max = MAX_ADDRESS_LENGTH, 
          message = "Address must be between {min} and {max} characters")
    private String address;
    
    @NotBlank(message = "Phone number is required")
    @Size(max = MAX_PHONE_LENGTH, message = "Phone number cannot exceed {max} characters")
    private String phone;
    
    @NotNull(message = "Opening time is required")
    private LocalTime openingTime;
    
    @NotNull(message = "Closing time is required")
    private LocalTime closingTime;
    
    public CreateRestaurantRequest() {}
    
    public CreateRestaurantRequest(String name, String address, String phone, 
                                  LocalTime openingTime, LocalTime closingTime) {
        this.name = name;
        this.address = address;
        this.phone = phone;
        this.openingTime = openingTime;
        this.closingTime = closingTime;
    }
    
    // Getters and Setters
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    
    public String getAddress() { return address; }
    public void setAddress(String address) { this.address = address; }
    
    public String getPhone() { return phone; }
    public void setPhone(String phone) { this.phone = phone; }
    
    public LocalTime getOpeningTime() { return openingTime; }
    public void setOpeningTime(LocalTime openingTime) { this.openingTime = openingTime; }
    
    public LocalTime getClosingTime() { return closingTime; }
    public void setClosingTime(LocalTime closingTime) { this.closingTime = closingTime; }
}