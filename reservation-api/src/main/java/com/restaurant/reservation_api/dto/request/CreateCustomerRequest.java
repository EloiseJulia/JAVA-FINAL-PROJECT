package com.restaurant.reservation_api.dto.request;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

/**
 * DTO for creating a new customer.
 * Follows clean code: meaningful names, validation annotations, no abbreviations.
 */
public class CreateCustomerRequest {
    
    private static final int MIN_NAME_LENGTH = 2;
    private static final int MAX_NAME_LENGTH = 100;
    private static final int MAX_EMAIL_LENGTH = 100;
    private static final int MAX_PHONE_LENGTH = 20;
    
    @NotBlank(message = "Customer name is required")
    @Size(min = MIN_NAME_LENGTH, max = MAX_NAME_LENGTH, 
          message = "Name must be between {min} and {max} characters")
    private String name;
    
    @NotBlank(message = "Email address is required")
    @Email(message = "Invalid email format")
    @Size(max = MAX_EMAIL_LENGTH, message = "Email cannot exceed {max} characters")
    private String email;
    
    @NotBlank(message = "Phone number is required")
    @Pattern(regexp = "^\\+?[0-9\\s\\-\\(\\)]{10,}$", 
             message = "Invalid phone number format")
    @Size(max = MAX_PHONE_LENGTH, message = "Phone number cannot exceed {max} characters")
    private String phone;
    
    public CreateCustomerRequest() {}
    
    public CreateCustomerRequest(String name, String email, String phone) {
        this.name = name;
        this.email = email;
        this.phone = phone;
    }
    
    // Getters and Setters (camelCase)
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    
    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }
    
    public String getPhone() { return phone; }
    public void setPhone(String phone) { this.phone = phone; }
}