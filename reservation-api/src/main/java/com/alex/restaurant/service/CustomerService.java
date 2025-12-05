package com.alex.restaurant.service;

import com.alex.restaurant.dto.request.CustomerCreateRequest;
import com.alex.restaurant.dto.response.CustomerResponse;
import com.alex.restaurant.entity.Customer;
import com.alex.restaurant.exception.DuplicateResourceException;  // FIXED: Import new exception
import com.alex.restaurant.exception.ResourceNotFoundException;
import com.alex.restaurant.repository.CustomerRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;

@Service
public class CustomerService {
    @Autowired
    private CustomerRepository customerRepository;

    public CustomerResponse create(CustomerCreateRequest request) {
        // Check email unique (try-catch)
        try {
            Customer customer = new Customer();
            customer.setFirstName(request.getFirstName());
            customer.setLastName(request.getLastName());
            customer.setEmail(request.getEmail());
            customer.setPhone(request.getPhone());
            customer = customerRepository.save(customer);
            return CustomerResponse.builder()
                    .id(customer.getId())
                    .firstName(customer.getFirstName())
                    .lastName(customer.getLastName())
                    .email(customer.getEmail())
                    .phone(customer.getPhone())
                    .build();
        } catch (DataIntegrityViolationException e) {
            throw new DuplicateResourceException("Email already exists: " + request.getEmail());  // FIXED: Use 409 exception
        }
    }

    public CustomerResponse getById(Long id) {
        Customer customer = customerRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Customer not found with ID: " + id));
        return CustomerResponse.builder()
                .id(customer.getId())
                .firstName(customer.getFirstName())
                .lastName(customer.getLastName())
                .email(customer.getEmail())
                .phone(customer.getPhone())
                .build();
    }
}