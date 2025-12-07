package com.restaurant.service;

import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;
import com.restaurant.exception.InvalidReservationException;
import com.restaurant.model.Customer;
import com.restaurant.repository.CustomerRepository;

@Service
public class CustomerService {
    private final CustomerRepository customerRepository;

    public CustomerService(CustomerRepository customerRepository) {
        this.customerRepository = customerRepository;
    }

    public Customer createCustomer(Customer customer) {
        if (customer.getEmail() != null && customerRepository.findByEmail(customer.getEmail()).isPresent()) {
            throw new InvalidReservationException("Customer with email " + customer.getEmail() + " already exists");
        }

        if (customer.getPhone() != null && customerRepository.findByPhone(customer.getPhone()).isPresent()) {
            throw new InvalidReservationException("Customer with phone " + customer.getPhone() + " already exists");
        }

        return customerRepository.save(customer);
    }

    public Optional<Customer> getCustomerById(Long id) {
        return customerRepository.findById(id);
    }

    public List<Customer> getAllCustomers() {
        return customerRepository.findAll();
    }
}
