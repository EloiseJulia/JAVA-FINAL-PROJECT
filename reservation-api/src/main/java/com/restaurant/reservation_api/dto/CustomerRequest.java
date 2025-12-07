// File: src/main/java/com/restaurant/reservation_api/dto/CustomerRequest.java
package com.restaurant.reservation_api.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;

public class CustomerRequest {
    
    @NotBlank(message = "Customer name is mandatory")
    private String name;
    
    @NotBlank(message = "Phone number is mandatory")
    @Pattern(regexp = "^\\+?[0-9\\s()-]{7,20}$", message = "Invalid phone format")
    private String phone;
    
    @Email(message = "Invalid email format")
    private String email;
    
    // Getters and Setters
    public String getName() {
        return name;
    }
    
    public void setName(String name) {
        this.name = name;
    }
    
    public String getPhone() {
        return phone;
    }
    
    public void setPhone(String phone) {
        this.phone = phone;
    }
    
    public String getEmail() {
        return email;
    }
    
    public void setEmail(String email) {
        this.email = email;
    }
}