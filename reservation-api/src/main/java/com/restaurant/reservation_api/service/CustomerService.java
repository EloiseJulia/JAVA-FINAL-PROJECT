package com.restaurant.reservation_api.service;

import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.restaurant.reservation_api.dto.request.CustomerRequest;
import com.restaurant.reservation_api.dto.response.CustomerResponse;
import com.restaurant.reservation_api.exception.ResourceNotFoundException;
import com.restaurant.reservation_api.model.Customer;
import com.restaurant.reservation_api.repository.CustomerRepository;

@Service
public class CustomerService {
    
    @Autowired
    private CustomerRepository customerRepository;
    
    public CustomerResponse createCustomer(CustomerRequest request) {
        
        Optional<Customer> existing = customerRepository.findByPhoneNumber(request.getPhoneNumber());
        if (existing.isPresent()) {
            return toResponse(existing.get());
        }
        
        Customer customer = new Customer();
        customer.setName(request.getName());
        customer.setPhoneNumber(request.getPhoneNumber());
        
        Customer saved = customerRepository.save(customer);
        return toResponse(saved);
    }
    
    public CustomerResponse getCustomerById(Long id) {
        Customer customer = customerRepository.findById(id)
            .orElseThrow(() -> new ResourceNotFoundException("Customer", id));
        return toResponse(customer);
    }
    
    private CustomerResponse toResponse(Customer customer) {
        CustomerResponse response = new CustomerResponse();
        response.setId(customer.getId());
        response.setName(customer.getName());
        response.setPhoneNumber(customer.getPhoneNumber());
        return response;
    }
}

