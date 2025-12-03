package com.restaurant.reservation.service;

import com.restaurant.reservation.dto.request.CreateCustomerRequest;
import com.restaurant.reservation.dto.response.CustomerResponse;
import com.restaurant.reservation.exception.ConflictException;
import com.restaurant.reservation.exception.ResourceNotFoundException;
import com.restaurant.reservation.model.Customer;
import com.restaurant.reservation.repository.CustomerRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class CustomerService {

    private final CustomerRepository customerRepository;

    public CustomerService(CustomerRepository customerRepository) {
        this.customerRepository = customerRepository;
    }

    @Transactional
    public CustomerResponse registerCustomer(CreateCustomerRequest request) {
        if (customerRepository.existsByEmail(request.getEmail())) {
            throw new ConflictException("Customer with email " + request.getEmail() + " already exists");
        }

        Customer customer = new Customer(
            request.getFirstName(),
            request.getLastName(),
            request.getEmail(),
            request.getPhoneNumber()
        );

        Customer savedCustomer = customerRepository.save(customer);
        return mapToCustomerResponse(savedCustomer);
    }

    public CustomerResponse getCustomerById(Long id) {
        Customer customer = customerRepository.findById(id)
            .orElseThrow(() -> new ResourceNotFoundException("Customer not found with id: " + id));
        return mapToCustomerResponse(customer);
    }

    private CustomerResponse mapToCustomerResponse(Customer customer) {
        CustomerResponse response = new CustomerResponse();
        response.setId(customer.getId());
        response.setFirstName(customer.getFirstName());
        response.setLastName(customer.getLastName());
        response.setEmail(customer.getEmail());
        response.setPhoneNumber(customer.getPhoneNumber());
        return response;
    }
}

