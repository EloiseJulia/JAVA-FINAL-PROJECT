package com.restaurant.restaurant_api.service;

import com.restaurant.restaurant_api.dto.CreateCustomerRequest;
import com.restaurant.restaurant_api.dto.CustomerResponse;
import com.restaurant.restaurant_api.exception.ResourceNotFoundException;
import com.restaurant.restaurant_api.model.Customer;
import com.restaurant.restaurant_api.repository.CustomerRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class CustomerService {

    private final CustomerRepository customerRepository;

    public CustomerService(CustomerRepository customerRepository) {
        this.customerRepository = customerRepository;
    }

    @Transactional
    public CustomerResponse createCustomer(CreateCustomerRequest request) {
        Customer customer = new Customer();
        customer.setName(request.name());
        customer.setEmail(request.email());
        customer.setPhone(request.phone());
        customer = customerRepository.save(customer);
        return toResponse(customer);
    }

    public Customer getCustomerById(Long id) {
        if (id == null) {
            throw new ResourceNotFoundException("Customer ID cannot be null");
        }
        return customerRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Customer not found with ID: " + id));
    }

    public CustomerResponse getCustomerResponseById(Long id) {
        Customer customer = getCustomerById(id);
        return toResponse(customer);
    }

    private CustomerResponse toResponse(Customer customer) {
        return new CustomerResponse(
                customer.getId(),
                customer.getName(),
                customer.getEmail(),
                customer.getPhone());
    }
}
