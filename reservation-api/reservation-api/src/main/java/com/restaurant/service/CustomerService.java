package com.restaurant.service;

import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;
import com.restaurant.model.Customer;
import com.restaurant.repository.CustomerRepository;

@Service
public class CustomerService {
    private final CustomerRepository customerRepository;

    public CustomerService(CustomerRepository customerRepository) {
        this.customerRepository = customerRepository;
    }

    public Customer createCustomer(Customer customer) {
        // 可以添加一个验证逻辑，现在还没写
        return customerRepository.save(customer);
    }

    public Optional<Customer> getCustomerById(Long id) {
        return customerRepository.findById(id);
    }

    public List<Customer> getAllCustomers() {
        return customerRepository.findAll();
    }
}
