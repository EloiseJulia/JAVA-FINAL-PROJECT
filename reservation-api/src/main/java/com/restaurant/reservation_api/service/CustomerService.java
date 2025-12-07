package com.restaurant.reservation_api.service;

import org.springframework.stereotype.Service;

import com.restaurant.reservation_api.dto.request.CreateCustomerRequest;
import com.restaurant.reservation_api.dto.response.CustomerResponse;
import com.restaurant.reservation_api.exception.ConflictException;
import com.restaurant.reservation_api.exception.ResourceNotFoundException;
import com.restaurant.reservation_api.model.CustomerModel;
import com.restaurant.reservation_api.repository.CustomerRepository;

@Service
public class CustomerService {

    private final CustomerRepository customerRepository;

    public CustomerService(CustomerRepository customerRepository) {
        this.customerRepository = customerRepository;
    }

    // Register a new customer
    public CustomerResponse createCustomer(CreateCustomerRequest request) {
        // Check if email is exist
        if (customerRepository.findByEmail(request.getEmail()) != null) {
            throw new ConflictException("Email " + request.getEmail() + " is exsit");
        }

        // Conver Request DTO to Entity
        CustomerModel customer = new CustomerModel();
        customer.setName(request.getNamel());
        customer.setEmail(request.getEmail());

        CustomerModel savedCustomer = customerRepository.save(customer);

        // Conver Entity to Response DTO
        return toCustomerResponse(savedCustomer);
    }

    // view customer profile
    public CustomerResponse getCustomerById(Long id) {
        CustomerModel customer = customerRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Customer not found with ID: " + id));
        return toCustomerResponse(customer);
    }

    private CustomerResponse toCustomerResponse(CustomerModel customer) {
        // Convert Request DTO to Entity
        CustomerResponse response = new CustomerResponse();
        response.setId(customer.getId());
        response.setName(customer.getName());
        response.setEmail(customer.getEmail());
        return response;
    }
}
