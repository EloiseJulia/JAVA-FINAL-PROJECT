package com.restaurant.restaurant_api.service;

import com.restaurant.restaurant_api.exception.ConflictException;
import com.restaurant.restaurant_api.exception.NotFoundException;
import com.restaurant.restaurant_api.model.Customer;
import com.restaurant.restaurant_api.repository.CustomerRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional
public class CustomerService {

    private final CustomerRepository customerRepository;

    public CustomerService(CustomerRepository customerRepository) {
        this.customerRepository = customerRepository;
    }

    @Transactional(readOnly = true)
    public Customer findById(Long customerId) {
        return customerRepository.findById(customerId)
                .orElseThrow(() -> new NotFoundException("Customer not found: " + customerId));
    }

    @Transactional(readOnly = true)
    public List<Customer> findAll() {
        return customerRepository.findAll();
    }

    /**
     * 注册新顾客 (email 唯一性检查)
     */
    public Customer register(Customer customer) {
        if (customer.getEmail() != null && customerRepository.existsByEmail(customer.getEmail())) {
            throw new ConflictException("Email already registered: " + customer.getEmail());
        }
        return customerRepository.save(customer);
    }

    /**
     * 更新（示例）：简短更新实现（根据需要扩展）
     */
    public Customer update(Long customerId, Customer update) {
        Customer exist = findById(customerId);
        if (update.getName() != null) exist.setName(update.getName());
        if (update.getPhone() != null) exist.setPhone(update.getPhone());
        if (update.getEmail() != null && !update.getEmail().equals(exist.getEmail())) {
            if (customerRepository.existsByEmail(update.getEmail())) {
                throw new ConflictException("Email already used: " + update.getEmail());
            }
            exist.setEmail(update.getEmail());
        }
        return customerRepository.save(exist);
    }
}
