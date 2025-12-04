package com.restaurant.reservation_api.service;

import org.springframework.stereotype.Service;

import com.restaurant.reservation_api.dto.AddCustomerRequest;
import com.restaurant.reservation_api.dto.CustomerResponse;
import com.restaurant.reservation_api.model.Customer;
import com.restaurant.reservation_api.repository.CustomerRepository;

import jakarta.persistence.EntityNotFoundException;

@Service
public class CustomerService {
    private final CustomerRepository customerRepository;

    public CustomerService(CustomerRepository customerRepository) {
        this.customerRepository = customerRepository;
    }

    public CustomerResponse addCustomer(AddCustomerRequest req) {
        Customer customer = buildCustomer(req);
        Customer savedCustomer = customerRepository.save(customer);
        return convertToResponse(savedCustomer);
    }

    public CustomerResponse getCustomer(Long id) {
        Customer customer = customerRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Customer not found with id: " + id));
        return convertToResponse(customer);
    }

    private Customer buildCustomer(AddCustomerRequest req) {
        Customer customer = new Customer();
        customer.setName(req.getName());
        customer.setPhone(req.getPhone());
        customer.setEmail(req.getEmail());

        return customer;
    }

    private CustomerResponse convertToResponse(Customer customer) {
        return new CustomerResponse(
                customer.getName(),
                customer.getEmail(),
                customer.getPhone());
    }
}
