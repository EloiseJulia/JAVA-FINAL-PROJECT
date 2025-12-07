package com.restaurant.reservation_api.dto.request;

import com.restaurant.reservation_api.util.Constants;
import jakarta.validation.constraints.*;
import java.time.LocalTime;

public class CreateRestaurantRequest {
    
    @NotBlank(message = "Restaurant name is required")
    @Size(min = Constants.MIN_NAME_LENGTH, 
          max = Constants.MAX_NAME_LENGTH, 
          message = "Name must be between \" + Constants.MIN_NAME_LENGTH + \" and \" + Constants.MAX_NAME_LENGTH + \" characterss")
    private String name;
    
    @NotBlank(message = "Address is required")
    private String address;
    
    @Pattern(regexp = Constants.PHONE_REGEX, 
             message = "Invalid phone number format")
    private String phone;
    
    @NotNull(message = "Opening time is required")
    private LocalTime openingTime;
    
    @NotNull(message = "Closing time is required")
    private LocalTime closingTime;
    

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