package com.restaurant.service;

import com.restaurant.dto.request.CreateCustomerRequest;
import com.restaurant.exception.ConflictException;
import com.restaurant.exception.ResourceNotFoundException;
import com.restaurant.model.Customer;
import com.restaurant.repository.CustomerRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.Objects;

@Service
public class CustomerService {
    private final CustomerRepository customerRepository;
    public CustomerService(CustomerRepository customerRepository) { this.customerRepository = customerRepository; }

    @Transactional
    public Customer create(CreateCustomerRequest req) {
        Objects.requireNonNull(req, "CreateCustomerRequest is required");
        Objects.requireNonNull(req.email, "email is required");
        Objects.requireNonNull(req.fullName, "fullName is required");
        var existing = customerRepository.findByEmail(req.email);
        if (existing.isPresent()) {
            throw new ConflictException("Email already registered");
        }
        var c = new Customer(req.fullName, req.email, req.phone);
        return customerRepository.save(c);
    }

    @SuppressWarnings("null")
    public Customer findById(Long id) {
        return customerRepository.findById(id).orElseThrow(() -> new ResourceNotFoundException("Customer not found"));
    }
}

