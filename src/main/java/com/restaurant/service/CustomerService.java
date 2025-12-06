package com.restaurant.service;

import com.restaurant.DTO.request.CreateCustomerRequest;
import com.restaurant.DTO.response.CustomerResponse;
import com.restaurant.exception.ConflictException;
import com.restaurant.exception.ResourceNotFoundException;
import com.restaurant.entity.Customer;
import com.restaurant.repo.CustomerRepo;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class CustomerService {

    private final CustomerRepo customerRepository;

    public CustomerService(CustomerRepo customerRepository) {
        this.customerRepository = customerRepository;
    }

    @Transactional
    public CustomerResponse createCustomer(CreateCustomerRequest request) {
        if (customerRepository.findByEmail(request.getEmail()).isPresent()) {
            throw new ConflictException("Customer with email '" + request.getEmail() + "' already exists");
        }

        if (customerRepository.findByPhone(request.getPhone()).isPresent()) {
            throw new ConflictException("Customer with phone '" + request.getPhone() + "' already exists");
        }

        Customer customer = new Customer(
                request.getName(),
                request.getPhone(),
                request.getEmail());

        Customer savedCustomer = customerRepository.save(customer);
        return mapToCustomerResponse(savedCustomer);
    }

    public CustomerResponse getCustomerById(Long id) {
        Customer customer = customerRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Customer not found with ID: " + id));
        return mapToCustomerResponse(customer);
    }

    public List<CustomerResponse> getAllCustomers() {
        return customerRepository.findAll().stream()
                .map(this::mapToCustomerResponse)
                .collect(Collectors.toList());
    }

    @Transactional
    public CustomerResponse updateCustomer(Long id, CreateCustomerRequest request) {
        Customer existingCustomer = customerRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Customer not found with ID: " + id));

        // Check for duplicate email (if changed)
        if (!existingCustomer.getEmail().equals(request.getEmail()) &&
                customerRepository.findByEmail(request.getEmail()).isPresent()) {
            throw new ConflictException("Customer with email '" + request.getEmail() + "' already exists");
        }

        // Check for duplicate phone (if changed)
        if (!existingCustomer.getPhone().equals(request.getPhone()) &&
                customerRepository.findByPhone(request.getPhone()).isPresent()) {
            throw new ConflictException("Customer with phone '" + request.getPhone() + "' already exists");
        }

        existingCustomer.setName(request.getName());
        existingCustomer.setPhone(request.getPhone());
        existingCustomer.setEmail(request.getEmail());

        Customer updatedCustomer = customerRepository.save(existingCustomer);
        return mapToCustomerResponse(updatedCustomer);
    }

    @Transactional
    public void deleteCustomer(Long id) {
        if (!customerRepository.existsById(id)) {
            throw new ResourceNotFoundException("Customer not found with ID: " + id);
        }
        customerRepository.deleteById(id);
    }

    private CustomerResponse mapToCustomerResponse(Customer customer) {
        return new CustomerResponse(
                customer.getId(),
                customer.getName(),
                customer.getPhone(),
                customer.getEmail());
    }
}