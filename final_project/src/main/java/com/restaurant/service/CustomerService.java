package com.restaurant.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;  // 已有的

import com.restaurant.dto.request.CreateCustomerRequest;  // 添加这个
import com.restaurant.dto.response.CustomerResponse;
import com.restaurant.exception.ResourceAlreadyExistsException;
import com.restaurant.exception.ResourceNotFoundException;
import com.restaurant.model.Customer;
import com.restaurant.repository.CustomerRepository;

// ... 其余代码不变

@Service
public class CustomerService {
    private final CustomerRepository customerRepository;

    @Autowired
    public CustomerService(CustomerRepository customerRepository) {
        this.customerRepository = customerRepository;
    }

    @Transactional
    public CustomerResponse createCustomer(CreateCustomerRequest request) {
        if (customerRepository.findByEmail(request.getEmail()).isPresent()) {
            throw new ResourceAlreadyExistsException("Customer with email " + request.getEmail() + " already exists");
        }
        Customer customer = new Customer(request.getName(), request.getEmail(), request.getPhone());
        Customer saved = customerRepository.save(customer);
        return new CustomerResponse(saved.getId(), saved.getName(), saved.getEmail(), saved.getPhone());
    }

    public CustomerResponse getCustomer(Long id) {
        Customer customer = customerRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Customer not found with id " + id));
        return new CustomerResponse(customer.getId(), customer.getName(), customer.getEmail(), customer.getPhone());
    }
}