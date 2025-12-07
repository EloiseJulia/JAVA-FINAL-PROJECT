package com.restaurant.reservation_api.controller;

import com.restaurant.reservation_api.entity.Customer;
import com.restaurant.reservation_api.service.CustomerService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/customers")
public class CustomerController {

    private final CustomerService customerService;

    public CustomerController(CustomerService customerService) {
        this.customerService = customerService;
    }

    @PostMapping
    public Customer register(@RequestBody Customer customer) {
        return customerService.registerCustomer(customer);
    }

    @GetMapping("/{id}")
    public Customer getProfile(@PathVariable Long id) {
        return customerService.getCustomer(id);
    }
}