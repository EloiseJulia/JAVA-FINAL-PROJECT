package com.restaurant.dto.request;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public class CreateCustomerRequest {
    
    // Validation message constants
    public static final String ERROR_NAME_REQUIRED = "Name is required";
    public static final String ERROR_NAME_LENGTH = "Name must be 2-100 characters";
    public static final String ERROR_EMAIL_REQUIRED = "Email is required";
    public static final String ERROR_EMAIL_FORMAT = "Invalid email format";
    public static final String ERROR_PHONE_FORMAT = "Invalid phone number format";
    
    // Validation value constants
    public static final int MIN_NAME_LENGTH = 2;
    public static final int MAX_NAME_LENGTH = 100;
    
    // Pattern constants
    public static final String PHONE_PATTERN = "^\\+?[0-9]{10,15}$";
    
    @NotBlank(message = ERROR_NAME_REQUIRED)
    @Size(min = MIN_NAME_LENGTH, max = MAX_NAME_LENGTH, message = ERROR_NAME_LENGTH)
    private String name;
    
    @NotBlank(message = ERROR_EMAIL_REQUIRED)
    @Email(message = ERROR_EMAIL_FORMAT)
    private String email;
    
    @Pattern(regexp = PHONE_PATTERN, message = ERROR_PHONE_FORMAT)
    private String phone;
    
    public CreateCustomerRequest() {
    }
    
    public CreateCustomerRequest(String name, String email, String phone) {
        this.name = name;
        this.email = email;
        this.phone = phone;
    }
    
    // Getters and Setters
    public String getName() {
        return name;
    }
    
    public void setName(String name) {
        this.name = name;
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