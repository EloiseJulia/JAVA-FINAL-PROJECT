package com.example.restaurant_reservation_system.service;

import com.example.restaurant_reservation_system.exception.BusinessException;
import com.example.restaurant_reservation_system.exception.NotFoundException;
import com.example.restaurant_reservation_system.model.Customer;
import com.example.restaurant_reservation_system.repository.CustomerRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional
public class CustomerService {

    private final CustomerRepository customerRepository;

    public CustomerService(CustomerRepository customerRepository) {
        this.customerRepository = customerRepository;
    }

    public Customer registerCustomer(String fullName, String email, String phoneNumber) {
        if (customerRepository.existsByEmail(email)) {
            throw new BusinessException("Customer with email '" + email + "' already exists");
        }
        Customer customer = new Customer(fullName, email, phoneNumber);
        return customerRepository.save(customer);
    }

    public Customer getCustomerById(Long id) {
        return customerRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Customer not found with ID: " + id));
    }
}
