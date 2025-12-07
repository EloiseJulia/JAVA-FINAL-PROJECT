package com.restaurant.reservation_api.service;

import com.restaurant.reservation_api.dto.request.CreateCustomerRequest;
import com.restaurant.reservation_api.dto.response.CustomerResponse;
import com.restaurant.reservation_api.exception.ConflictException;
import com.restaurant.reservation_api.exception.ResourceNotFoundException;
import com.restaurant.reservation_api.model.entity.Customer;
import com.restaurant.reservation_api.repository.CustomerRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class CustomerService {

    private final CustomerRepository customerRepository;

    public CustomerService(CustomerRepository customerRepository) {
        this.customerRepository = customerRepository;
    }

    @Transactional
    public CustomerResponse registerCustomer(CreateCustomerRequest request) {

        if (customerRepository.existsByEmail(request.getEmail())) {
            throw new ConflictException("Email already registered");
        }

        Customer customer = new Customer(
                request.getName(),
                request.getEmail(),
                request.getPhoneNumber());
        Customer savedCustomer = customerRepository.save(customer);

        return mapToResponse(savedCustomer);
    }

    public CustomerResponse getCustomer(Long id) {
        Customer customer = customerRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Customer not found"));
        return mapToResponse(customer);
    }

    public List<CustomerResponse> getAllCustomers() {
        return customerRepository.findAll().stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    private CustomerResponse mapToResponse(Customer customer) {
        return new CustomerResponse(
                customer.getId(),
                customer.getName(),
                customer.getEmail(),
                customer.getPhoneNumber());
    }
}