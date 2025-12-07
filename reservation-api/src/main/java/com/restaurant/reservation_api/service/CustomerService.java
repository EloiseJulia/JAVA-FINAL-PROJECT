package com.restaurant.reservation_api.service;

import com.restaurant.reservation_api.entity.Customer;
import com.restaurant.reservation_api.exception.ResourceNotFoundException;
import com.restaurant.reservation_api.repository.CustomerRepository;
import org.springframework.stereotype.Service;

@Service
public class CustomerService {

    private final CustomerRepository customerRepo;

    public CustomerService(CustomerRepository customerRepo) {
        this.customerRepo = customerRepo;
    }

    // create a new customer
    public Customer registerCustomer(Customer customer) {
        return customerRepo.save(customer);
    }

    // get customer infomation
    public Customer getCustomer(Long id) {
        return customerRepo.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Customer not found"));
    }
}
