package com.restaurant.restaurant_api.service;

import com.restaurant.restaurant_api.model.entity.Customer;

import java.util.List;
import java.util.Optional;

public interface CustomerService {

    Customer createCustomer(Customer customer);

    Customer updateCustomer(Long customerId, Customer customer);

    Optional<Customer> getCustomerById(Long customerId);

    List<Customer> getAllCustomers();

    void deleteCustomer(Long customerId);
}
