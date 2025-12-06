package com.restaurant.reservationapi.dto.request;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

import static com.restaurant.reservationapi.config.AppConstraints.*;

public class UpdateCustomerRequest {
    @NotBlank(message = "Name cannot be blank")
    @Size(min = NAME_MIN_LENGTH, max = NAME_MAX_LENGTH,
            message = "Name must be between " + NAME_MIN_LENGTH + " and " + NAME_MAX_LENGTH + " characters")
    private String name;

    @NotBlank(message = "Email cannot be blank")
    @Email(message = "Invalid email format")
    @Size(max = EMAIL_MAX_LENGTH, message = "Email cannot exceed " + EMAIL_MAX_LENGTH + " characters")
    private String email;

    @NotBlank(message = "Phone number cannot be blank")
    @Size(max = PHONE_MAX_LENGTH, message = "Phone number cannot exceed " + PHONE_MAX_LENGTH + " characters")
    private String phoneNumber;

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
