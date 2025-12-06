package com.restaurant.reservation_api.dto.request;

import com.restaurant.reservation_api.util.ValidationConstants;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
public class CustomerRequest {
    
    @NotBlank(message = "Name is required")
    @Size(max = ValidationConstants.MAX_CUSTOMER_NAME_LENGTH, 
          message = "Name cannot exceed " + ValidationConstants.MAX_CUSTOMER_NAME_LENGTH + " characters")
    private String name;
    
    @NotBlank(message = "Phone number is required")
    @Pattern(regexp = ValidationConstants.PHONE_NUMBER_PATTERN, 
             message = "Phone number must be " + ValidationConstants.MIN_PHONE_LENGTH + 
                      "-" + ValidationConstants.MAX_PHONE_LENGTH + " digits")
    private String phoneNumber;
}

