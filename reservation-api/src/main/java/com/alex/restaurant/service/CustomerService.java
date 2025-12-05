package com.alex.restaurant.service;

import com.alex.restaurant.dto.request.CustomerCreateRequest;
import com.alex.restaurant.dto.response.CustomerResponse;
import com.alex.restaurant.entity.Customer;
import com.alex.restaurant.exception.ResourceNotFoundException;  // FIXED: Import for exception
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
            customer.setFirstName(request.getFirstName());  // FIXED: getFirstName() now works with @Data
            customer.setLastName(request.getLastName());  // FIXED: getLastName()
            customer.setEmail(request.getEmail());  // FIXED: getEmail()
            customer.setPhone(request.getPhone());  // FIXED: getPhone()
            customer = customerRepository.save(customer);
            return CustomerResponse.builder()  // FIXED: .builder() now works
                    .id(customer.getId())
                    .firstName(customer.getFirstName())
                    .lastName(customer.getLastName())
                    .email(customer.getEmail())
                    .phone(customer.getPhone())
                    .build();
        } catch (DataIntegrityViolationException e) {
            throw new ResourceNotFoundException("Email already exists: " + request.getEmail());  // FIXED: Use ResourceNotFound or create DuplicateEmailException
        }
    }

    public CustomerResponse getById(Long id) {
        Customer customer = customerRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Customer not found ID: " + id));
        return CustomerResponse.builder()  // FIXED: .builder()
                .id(customer.getId())
                .firstName(customer.getFirstName())
                .lastName(customer.getLastName())
                .email(customer.getEmail())
                .phone(customer.getPhone())
                .build();
    }
}