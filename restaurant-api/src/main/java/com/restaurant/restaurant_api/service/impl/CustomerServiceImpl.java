package com.restaurant.restaurant_api.service.impl;

import com.restaurant.restaurant_api.dto.request.customer.CreateCustomerRequest;
import com.restaurant.restaurant_api.dto.request.customer.UpdateCustomerRequest;
import com.restaurant.restaurant_api.dto.response.customer.CustomerResponse;
import com.restaurant.restaurant_api.dto.response.customer.CustomerSummaryResponse;
import com.restaurant.restaurant_api.exception.ConflictException;
import com.restaurant.restaurant_api.exception.ResourceNotFoundException;
import com.restaurant.restaurant_api.mapper.CustomerMapper;
import com.restaurant.restaurant_api.model.entity.Customer;
import com.restaurant.restaurant_api.repository.CustomerRepository;
import com.restaurant.restaurant_api.service.CustomerService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;
import java.util.Optional;

@Service
public class CustomerServiceImpl implements CustomerService {

    private final CustomerRepository customerRepository;
    private final CustomerMapper customerMapper;

    public CustomerServiceImpl(CustomerRepository customerRepository, CustomerMapper customerMapper) {
        this.customerRepository = customerRepository;
        this.customerMapper = customerMapper;
    }

    @Override
    @Transactional
    public Customer createCustomer(Customer customer) {
        // Check if email already exists
        if (customerRepository.findByEmail(customer.getEmail()).isPresent()) {
            throw new ConflictException("Email already registered: " + customer.getEmail());
        }
        return customerRepository.save(customer);
    }

    @Override
    @Transactional
    public Customer updateCustomer(Long customerId, Customer customer) {
        Customer existingCustomer = customerRepository.findById(customerId)
                .orElseThrow(() -> new ResourceNotFoundException("Customer not found with id: " + customerId));

        // Update fields
        if (customer.getFirstName() != null) {
            existingCustomer.setFirstName(customer.getFirstName());
        }
        if (customer.getLastName() != null) {
            existingCustomer.setLastName(customer.getLastName());
        }
        if (customer.getEmail() != null && !customer.getEmail().equals(existingCustomer.getEmail())) {
            // Check if new email already exists
            if (customerRepository.findByEmail(customer.getEmail()).isPresent()) {
                throw new ConflictException("Email already registered: " + customer.getEmail());
            }
            existingCustomer.setEmail(customer.getEmail());
        }
        if (customer.getPhone() != null) {
            existingCustomer.setPhone(customer.getPhone());
        }
        if (customer.getPassword() != null) {
            existingCustomer.setPassword(customer.getPassword());
        }

        return customerRepository.save(existingCustomer);
    }

    @Override
    public Optional<Customer> getCustomerById(Long customerId) {
        return customerRepository.findById(customerId);
    }

    @Override
    public List<Customer> getAllCustomers() {
        return customerRepository.findAll();
    }

    @Override
    @Transactional
    public void deleteCustomer(Long customerId) {
        if (!customerRepository.existsById(customerId)) {
            throw new ResourceNotFoundException("Customer not found with id: " + customerId);
        }
        customerRepository.deleteById(customerId);
    }

    public CustomerResponse createCustomer(CreateCustomerRequest request) {
        // Convert request to entity
        Customer customer = customerMapper.toEntity(request);

        // Set password (from request)
        customer.setPassword(request.getPassword());

        // Save customer
        Customer savedCustomer = createCustomer(customer);

        // Convert to response
        return customerMapper.toResponse(savedCustomer);
    }

    public CustomerResponse updateCustomer(Long customerId, UpdateCustomerRequest request) {
        // Get existing customer
        Customer existingCustomer = customerRepository.findById(customerId)
                .orElseThrow(() -> new ResourceNotFoundException("Customer not found with id: " + customerId));

        // Update from request
        customerMapper.updateEntityFromRequest(existingCustomer, request);

        // Save updated customer
        Customer updatedCustomer = customerRepository.save(existingCustomer);

        // Convert to response
        return customerMapper.toResponse(updatedCustomer);
    }

    public CustomerResponse getCustomerResponseById(Long customerId) {
        Customer customer = customerRepository.findById(customerId)
                .orElseThrow(() -> new ResourceNotFoundException("Customer not found with id: " + customerId));
        return customerMapper.toResponse(customer);
    }

    public List<CustomerSummaryResponse> getAllCustomerSummaries() {
        return customerRepository.findAll().stream()
                .map(customerMapper::toSummaryResponse)
                .collect(Collectors.toList());
    }

    public CustomerResponse getCurrentCustomerProfile() {
        Customer customer = customerRepository.findAll().stream()
                .findFirst()
                .orElseThrow(() -> new ResourceNotFoundException("No customers found"));
        return customerMapper.toResponse(customer);
    }
}