package com.restaurant.reservation_api.model; 

import jakarta.persistence.Column;
import jakarta.persistence.Entity; 
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.Data;

import static com.restaurant.reservation_api.util.ValidationConstants.*;

@Data 
@Entity
@Table(name = "customers")
public class Customer {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank(message = "Customer name is required")
    @Size(max = MAX_CUSTOMER_NAME_LENGTH, message = "Customer name cannot exceed " + MAX_CUSTOMER_NAME_LENGTH + " characters")
    @Column(nullable = false)
    private String name;

    @NotBlank(message = "Phone number is required")
    @Pattern(regexp = PHONE_NUMBER_PATTERN, message = "Phone number must be " + MIN_PHONE_LENGTH + "-" + MAX_PHONE_LENGTH + " digits")
    @Column(nullable = false, length = MAX_PHONE_LENGTH) 
    private String phoneNumber;
}