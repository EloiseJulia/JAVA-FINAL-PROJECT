package com.restaurant.service;

import com.restaurant.model.Customer;
import com.restaurant.repository.CustomerRepository;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

/**
 * Service for handling customer operations.
 */
@Service
public class CustomerService {

    private final CustomerRepository customerRepository;

    public CustomerService(CustomerRepository customerRepository) {
        this.customerRepository = customerRepository;
    }

    /** Create a new customer */
    public Customer createCustomer(Customer customer) {

        // Check if name + phone last 4 digits already registered
        String suffix = customer.getPhone().substring(customer.getPhone().length() - 4);
        if (customerRepository.findByNameContainingIgnoreCaseAndPhoneEndingWith(customer.getName(), suffix)
                .isPresent()) {
            throw new IllegalArgumentException("Customer already exists (name + phone last 4 digits)");
        }

        // Email unique check (optional)
        if (customer.getEmail() != null &&
                customerRepository.findByEmail(customer.getEmail()).isPresent()) {
            throw new IllegalArgumentException("Email already registered");
        }

        return customerRepository.save(customer);
    }

    /** Get all customers */
    public List<Customer> getAllCustomers() {
        return customerRepository.findAll();
    }

    /** Get customer by ID */
    public Customer getCustomerById(Long id) {
        return customerRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Customer not found"));
    }

    /** Find customer by name + last 4-digits of phone */
    public Customer findCustomerForReservation(String name, String phoneSuffix) {
        return customerRepository.findByNameContainingIgnoreCaseAndPhoneEndingWith(name, phoneSuffix)
                .orElseThrow(() -> new IllegalArgumentException("Customer not found"));
    }

    /** Update customer info */
    public Customer updateCustomer(Long id, Customer updated) {
        Customer customer = getCustomerById(id);

        // If email changed, check for uniqueness
        if (updated.getEmail() != null &&
                !updated.getEmail().equals(customer.getEmail()) &&
                customerRepository.findByEmail(updated.getEmail()).isPresent()) {
            throw new IllegalArgumentException("Email already registered by others");
        }

        customer.setName(updated.getName());
        customer.setEmail(updated.getEmail());
        customer.setPhone(updated.getPhone());

        return customerRepository.save(customer);
    }

    /** Delete customer */
    public void deleteCustomer(Long id) {
        customerRepository.deleteById(id);
    }
}
