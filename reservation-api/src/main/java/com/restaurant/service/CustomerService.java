package com.restaurant.service;

import com.restaurant.dto.CustomerRequest;
import com.restaurant.entity.Customer;
import com.restaurant.exception.BusinessException;
import com.restaurant.repository.CustomerRepository;
import org.springframework.stereotype.Service;

@Service
public class CustomerService {
    private final CustomerRepository customerRepo;

    public CustomerService(CustomerRepository customerRepo) {
        this.customerRepo = customerRepo;
    }

    public Customer registerCustomer(CustomerRequest request) {
        if (customerRepo.existsByEmail(request.getEmail())) {
            throw new BusinessException("Email already registered");
        }
        Customer customer = new Customer();
        customer.setFirstName(request.getFirstName());
        customer.setLastName(request.getLastName());
        customer.setEmail(request.getEmail());
        customer.setPhoneNumber(request.getPhoneNumber());
        return customerRepo.save(customer);
    }
}