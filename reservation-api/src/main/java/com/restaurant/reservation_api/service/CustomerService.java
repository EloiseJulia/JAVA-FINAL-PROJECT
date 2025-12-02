package com.restaurant.reservation_api.service;

import com.restaurant.reservation_api.dto.request.CustomerRequest;
import com.restaurant.reservation_api.dto.response.CustomerResponse;
import com.restaurant.reservation_api.model.Customer;
import com.restaurant.reservation_api.exception.DuplicateResourceException;
import com.restaurant.reservation_api.exception.ResourceNotFoundException;
import com.restaurant.reservation_api.repository.CustomerRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Objects;

@Service
@Transactional
public class CustomerService {
    private static final String CUSTOMER_NOT_FOUND = "Customer not found with id: %d";
    private static final String EMAIL_ALREADY_EXISTS = "Customer with email %s already exists";

    private final CustomerRepository customerRepository;

    public CustomerService(CustomerRepository customerRepository) {
        this.customerRepository = customerRepository;
    }

    public CustomerResponse createCustomer(CustomerRequest request) {
        validateEmailUniqueness(request.getEmail());
        Customer customer = mapToEntity(request);
        Objects.requireNonNull(customer, "Customer cannot be null");
        Customer savedCustomer = customerRepository.save(customer);
        return mapToResponse(savedCustomer);
    }

    @Transactional(readOnly = true)
    public CustomerResponse getCustomerById(Long id) {
        Customer customer = findCustomerById(id);
        return mapToResponse(customer);
    }

    private void validateEmailUniqueness(String email) {
        if (customerRepository.findByEmail(email).isPresent()) {
            throw new DuplicateResourceException(String.format(EMAIL_ALREADY_EXISTS, email));
        }
    }

    private Customer findCustomerById(Long id) {
        Objects.requireNonNull(id, "Customer ID cannot be null");
        return customerRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(String.format(CUSTOMER_NOT_FOUND, id)));
    }

    private Customer mapToEntity(CustomerRequest request) {
        return new Customer(
                request.getFirstName(),
                request.getLastName(),
                request.getEmail(),
                request.getPhoneNumber());
    }

    private CustomerResponse mapToResponse(Customer customer) {
        return new CustomerResponse(
                customer.getId(),
                customer.getFirstName(),
                customer.getLastName(),
                customer.getEmail(),
                customer.getPhoneNumber(),
                customer.getCreatedAt());
    }

}
