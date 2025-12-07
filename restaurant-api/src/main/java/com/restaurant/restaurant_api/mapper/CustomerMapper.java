package com.restaurant.restaurant_api.mapper;

import com.restaurant.restaurant_api.dto.request.customer.CreateCustomerRequest;
import com.restaurant.restaurant_api.dto.request.customer.UpdateCustomerRequest;
import com.restaurant.restaurant_api.dto.response.customer.CustomerResponse;
import com.restaurant.restaurant_api.dto.response.customer.CustomerSummaryResponse;
import com.restaurant.restaurant_api.model.entity.Customer;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;

@Component
public class CustomerMapper {

    /**
     * Convert CreateCustomerRequest to Customer entity
     */
    public Customer toEntity(CreateCustomerRequest request) {
        if (request == null) {
            return null;
        }

        Customer customer = new Customer();
        customer.setFirstName(request.getFirstName());
        customer.setLastName(request.getLastName());
        customer.setEmail(request.getEmail());
        // FIX: Change phoneNumber to phone (match entity field name)
        customer.setPhone(request.getPhone());
        customer.setCreatedAt(LocalDateTime.now());
        customer.setPassword(request.getPassword());
        return customer;
    }

    /**
     * Convert Customer entity to CustomerResponse
     */
    public CustomerResponse toResponse(Customer customer) {
        if (customer == null) {
            return null;
        }

        return CustomerResponse.builder()
                .id(customer.getId())
                .firstName(customer.getFirstName())
                .lastName(customer.getLastName())
                .email(customer.getEmail())
                // FIX: Change phoneNumber to phone (match entity field name)
                .phone(customer.getPhone())
                .createdAt(customer.getCreatedAt())
                .updatedAt(customer.getUpdatedAt())
                .build();
    }

    /**
     * Convert Customer entity to CustomerSummaryResponse
     */
    public CustomerSummaryResponse toSummaryResponse(Customer customer) {
        if (customer == null) {
            return null;
        }

        return CustomerSummaryResponse.builder()
                .id(customer.getId())
                .firstName(customer.getFirstName())
                .lastName(customer.getLastName())
                .email(customer.getEmail())
                // FIX: Change phoneNumber to phone (match entity field name)
                .phone(customer.getPhone())
                .build();
    }

    /**
     * Update existing Customer entity with UpdateCustomerRequest data
     */
    public void updateEntityFromRequest(Customer existingCustomer, UpdateCustomerRequest request) {
        if (existingCustomer == null || request == null) {
            return;
        }

        if (request.getFirstName() != null) {
            existingCustomer.setFirstName(request.getFirstName());
        }
        if (request.getLastName() != null) {
            existingCustomer.setLastName(request.getLastName());
        }
        if (request.getEmail() != null) {
            existingCustomer.setEmail(request.getEmail());
        }
        // FIX: Change phoneNumber to phone (match entity field name)
        if (request.getPhone() != null) {
            existingCustomer.setPhone(request.getPhone());
        }

        existingCustomer.setUpdatedAt(LocalDateTime.now());
    }
}