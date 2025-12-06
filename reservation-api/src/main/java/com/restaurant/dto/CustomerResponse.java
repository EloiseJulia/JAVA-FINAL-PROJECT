package com.restaurant.dto;

import com.restaurant.model.Customer;
import io.swagger.v3.oas.annotations.media.Schema;

/**
 * DTO for customer responses.
 * Does not expose internal relationships like reservations list.
 */
@Schema(description = "Customer information")
public class CustomerResponse {

    @Schema(description = "Customer ID", example = "1")
    private Long id;
    
    @Schema(description = "Customer name", example = "John Doe")
    private String name;
    
    @Schema(description = "Email address", example = "john.doe@example.com")
    private String email;
    
    @Schema(description = "Phone number", example = "+33-6-12-34-56-78")
    private String phoneNumber;

    public CustomerResponse() {
    }

    public CustomerResponse(Long id, String name, String email, String phoneNumber) {
        this.id = id;
        this.name = name;
        this.email = email;
        this.phoneNumber = phoneNumber;
    }

    /**
     * Creates a CustomerResponse from a Customer entity.
     *
     * @param customer the customer entity
     * @return the customer response DTO
     */
    public static CustomerResponse fromEntity(Customer customer) {
        return new CustomerResponse(
                customer.getId(),
                customer.getName(),
                customer.getEmail(),
                customer.getPhoneNumber()
        );
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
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

