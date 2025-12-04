package com.restaurant.dto;

import jakarta.validation.constraints.Email;

/**
 * DTO for updating an existing customer.
 * All fields are optional - only provided fields will be updated.
 */
public class UpdateCustomerRequest {

    private String name;

    @Email(message = "Invalid email format")
    private String email;

    private String phoneNumber;

    public UpdateCustomerRequest() {
    }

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

    public String getPhoneNumber() {
        return phoneNumber;
    }

    public void setPhoneNumber(String phoneNumber) {
        this.phoneNumber = phoneNumber;
    }
}

