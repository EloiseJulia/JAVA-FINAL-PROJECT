package com.restaurant.reservation_api.dto.request;

import jakarta.validation.constraints.*;

/**
 * Request body for creating a new customer.
 * Used in POST /api/customers
 */
public record CreateCustomerRequest(

        @NotBlank(message = "Name is required") @Size(min = 2, max = 100, message = "Name must be between 2 and 100 characters") String name,

        @NotBlank(message = "Email is required") @Email(message = "Email should be valid") String email,

        @NotBlank(message = "Phone is required") @Pattern(regexp = "^\\+?[0-9]{8,15}$", message = "Phone number format is invalid") String phone) {
}
