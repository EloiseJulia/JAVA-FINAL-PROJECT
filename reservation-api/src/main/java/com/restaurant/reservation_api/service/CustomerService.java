// src/main/java/com/restaurant/reservation_api/service/CustomerService.java
package com.restaurant.reservation_api.service;

import com.restaurant.reservation_api.dto.request.CreateCustomerRequest;
import com.restaurant.reservation_api.exception.NotFoundException;
import com.restaurant.reservation_api.model.Customer;
import com.restaurant.reservation_api.repository.CustomerRepository;
import jakarta.validation.constraints.NotNull;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Objects;

@Service
public class CustomerService {

    @Autowired
    private final CustomerRepository repository;

    public CustomerService(CustomerRepository repository) {
        this.repository = Objects.requireNonNull(repository);
    }

    @Transactional
    public @NotNull Customer createCustomer(CreateCustomerRequest req) {
        Customer customer = Customer.builder()
                .name(req.name())
                .phone(req.phone())
                .email(req.email())
                .build();
        Customer saved = repository.save(customer);
        return Objects.requireNonNull(saved);
    }

    public @NotNull Customer getCustomer(Long id) {
        return repository.findById(Objects.requireNonNull(id))
                .orElseThrow(() -> new NotFoundException("Customer not found"));
    }
}