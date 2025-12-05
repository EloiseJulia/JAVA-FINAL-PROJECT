package com.restaurant.reservation_api.service;

import com.restaurant.reservation_api.dto.CustomerDTO;
import com.restaurant.reservation_api.dto.CreateCustomerRequest;
import com.restaurant.reservation_api.entity.Customer;
import com.restaurant.reservation_api.exception.DuplicateResourceException;
import com.restaurant.reservation_api.exception.ResourceNotFoundException;
import com.restaurant.reservation_api.repository.CustomerRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional
public class CustomerService {
    
    private final CustomerRepository customerRepository;
    
    public CustomerService(CustomerRepository customerRepository) {
        this.customerRepository = customerRepository;
    }
    
    public CustomerDTO createCustomer(CreateCustomerRequest request) {
        if (customerRepository.findByEmail(request.email()).isPresent()) {
            throw new DuplicateResourceException("Customer with email " + request.email() + " already exists");
        }
        
        Customer customer = new Customer(
            request.firstName(),
            request.lastName(),
            request.email(),
            request.phone()
        );
        
        Customer saved = customerRepository.save(customer);
        return convertToDTO(saved);
    }
    
    public CustomerDTO getCustomerById(Long id) {
        Customer customer = customerRepository.findById(id)
            .orElseThrow(() -> new ResourceNotFoundException("Customer not found with id: " + id));
        return convertToDTO(customer);
    }
    
    private CustomerDTO convertToDTO(Customer customer) {
        return new CustomerDTO(
            customer.getId(),
            customer.getFirstName(),
            customer.getLastName(),
            customer.getEmail(),
            customer.getPhone()
        );
    }
}

