package com.restaurant.reservation_api.dto.request;

import com.restaurant.reservation_api.util.Constants;
import jakarta.validation.constraints.*;

public class CreateCustomerRequest {
    
    @NotBlank(message = "Full name is required")
    @Size(min = Constants.MIN_NAME_LENGTH, 
          max = Constants.MAX_NAME_LENGTH, 
          message = "Name must be between \" + Constants.MIN_NAME_LENGTH + \" and \" + Constants.MAX_NAME_LENGTH + \" characters")
    private String fullName;
    
    @NotBlank(message = "Email is required")
    @Email(message = "Invalid email format")
    @Size(max = Constants.EMAIL_MAX_LENGTH, 
          message = "Email cannot exceed \" + Constants.EMAIL_MAX_LENGTH + \" characters")
    private String email;
    
    @Pattern(regexp = Constants.PHONE_REGEX, 
             message = "Invalid phone number format")
    private String phone;
    
    public String getFullName() {
        return fullName;
    }
    
    public void setFullName(String fullName) {
        this.fullName = fullName;
    }
    
    public String getEmail() {
        return email;
    }
    
    public void setEmail(String email) {
        this.email = email;
    }
    
    public String getPhone() {
        return phone;
    }
    
    public void setPhone(String phone) {
        this.phone = phone;
    }
}