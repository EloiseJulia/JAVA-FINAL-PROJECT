package com.restaurant.controller;

import com.restaurant.model.Customer;
import com.restaurant.repository.CustomerRepository;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/customers")
public class CustomerController {

    private final CustomerRepository repo;

    public CustomerController(CustomerRepository repo) {
        this.repo = repo;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Customer create(@RequestBody Customer customer) {
        return repo.save(customer);
    }

    @GetMapping("/{id}")
    public Customer get(@PathVariable Long id) {
        return repo.findById(id)
                   .orElseThrow(() -> new IllegalArgumentException("Customer not found"));
    }
}