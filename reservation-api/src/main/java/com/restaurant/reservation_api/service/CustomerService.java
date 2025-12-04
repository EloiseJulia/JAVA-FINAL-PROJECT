package com.restaurant.reservation_api.service;

import com.restaurant.reservation_api.dto.request.CreateCustomerRequest;
import com.restaurant.reservation_api.dto.response.CustomerResponse;
import com.restaurant.reservation_api.exception.ResourceNotFoundException;
import com.restaurant.reservation_api.entity.Customer;
import com.restaurant.reservation_api.repository.CustomerRepository;
import org.springframework.stereotype.Service;

@Service
public class CustomerService {
    private final CustomerRepository customerRepository;

    public CustomerService(CustomerRepository customerRepository) {
        this.customerRepository = customerRepository;
    }

    public CustomerResponse create(CreateCustomerRequest customerRequest) {
        Customer customer = new Customer(customerRequest.getName(), customerRequest.getEmail(),
                customerRequest.getPhone());
        Customer saved = customerRepository.save(customer);
        return new CustomerResponse(saved.getId(), saved.getName(), saved.getEmail(), saved.getPhone());
    }

    public Customer findEntity(Long id) {
        return customerRepository.findById(id).orElseThrow(() -> new ResourceNotFoundException("Customer not found"));
    }
}