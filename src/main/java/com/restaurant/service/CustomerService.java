package com.restaurant.service;

import com.restaurant.dto.request.CreateCustomerRequest;
import com.restaurant.dto.response.CustomerResponse;
import com.restaurant.exception.ConflictException;
import com.restaurant.exception.ResourceNotFoundException;
import com.restaurant.model.Customer;
import com.restaurant.repository.CustomerRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional
public class CustomerService {
    
    private static final String CUSTOMER_NOT_FOUND = "Customer not found with ID: ";
    private static final String EMAIL_ALREADY_EXISTS = "Email already exists: ";
    
    private final CustomerRepository customerRepository;
    
    public CustomerService(CustomerRepository customerRepository) {
        this.customerRepository = customerRepository;
    }
    
    public CustomerResponse createCustomer(CreateCustomerRequest request) {
        checkEmailExists(request.email());
        Customer customer = new Customer(request.name(), request.email(), request.phone());
        Customer saved = customerRepository.save(customer);
        return mapToResponse(saved);
    }
    
    public CustomerResponse getCustomerById(Long id) {
        Customer customer = findCustomerById(id);
        return mapToResponse(customer);
    }
    
    @Transactional(readOnly = true)
    public Customer findCustomerById(Long id) {
        return customerRepository.findById(id)
            .orElseThrow(() -> new ResourceNotFoundException(CUSTOMER_NOT_FOUND + id));
    }
    
    private void checkEmailExists(String email) {
        if (customerRepository.findByEmail(email).isPresent()) {
            throw new ConflictException(EMAIL_ALREADY_EXISTS + email);
        }
    }
    
    private CustomerResponse mapToResponse(Customer customer) {
        return new CustomerResponse(
            customer.getId(),
            customer.getName(),
            customer.getEmail(),
            customer.getPhone()
        );
    }
}

