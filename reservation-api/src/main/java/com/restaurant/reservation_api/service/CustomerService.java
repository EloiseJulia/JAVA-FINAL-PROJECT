package com.restaurant.reservation_api.service;

import com.restaurant.reservation_api.exception.BusinessException;
import com.restaurant.reservation_api.exception.ResourceNotFoundException;
import com.restaurant.reservation_api.model.Customer;
import com.restaurant.reservation_api.repository.CustomerRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * Service class for Customer business logic
 * Handles customer operations and validations
 */
@Service
@Transactional
public class CustomerService {

    @Autowired
    private CustomerRepository customerRepository;

    /**
     * Get all customers
     * 
     * @return list of all customers
     */
    public List<Customer> getAllCustomers() {
        return customerRepository.findAll();
    }

    /**
     * Get a customer by ID
     * 
     * @param id the customer ID
     * @return the customer
     * @throws ResourceNotFoundException if customer not found
     */
    public Customer getCustomerById(Long id) {
        return customerRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Customer", id));
    }

    /**
     * Create a new customer
     * Validates that email is unique
     * 
     * @param customer the customer to create
     * @return the created customer
     * @throws BusinessException if email already exists
     */
    public Customer createCustomer(Customer customer) {
        Customer existingCustomer = customerRepository.findByEmail(customer.getEmail());
        if (existingCustomer != null) {
            throw new BusinessException("Customer with email " + customer.getEmail() + " already exists");
        }
        return customerRepository.save(customer);
    }

    /**
     * Update an existing customer
     * 
     * @param id              the customer ID
     * @param customerDetails the updated customer details
     * @return the updated customer
     * @throws ResourceNotFoundException if customer not found
     * @throws BusinessException         if email is already taken by another
     *                                   customer
     */
    public Customer updateCustomer(Long id, Customer customerDetails) {
        Customer customer = getCustomerById(id);

        if (customerDetails.getName() != null) {
            customer.setName(customerDetails.getName());
        }

        if (customerDetails.getEmail() != null && !customerDetails.getEmail().equals(customer.getEmail())) {
            Customer existingCustomer = customerRepository.findByEmail(customerDetails.getEmail());
            if (existingCustomer != null) {
                throw new BusinessException("Email " + customerDetails.getEmail() + " is already in use");
            }
            customer.setEmail(customerDetails.getEmail());
        }

        if (customerDetails.getPhoneNumber() != null) {
            customer.setPhoneNumber(customerDetails.getPhoneNumber());
        }

        return customerRepository.save(customer);
    }

    /**
     * Delete a customer by ID
     * 
     * @param id the customer ID
     * @throws ResourceNotFoundException if customer not found
     */
    public void deleteCustomer(Long id) {
        Customer customer = getCustomerById(id);
        customerRepository.delete(customer);
    }

    /**
     * Find a customer by email
     * 
     * @param email the customer's email
     * @return the customer if found, null otherwise
     */
    public Customer findByEmail(String email) {
        return customerRepository.findByEmail(email);
    }
}
