package com.example.restaurant_reservation_system.controller;

import com.example.restaurant_reservation_system.dto.request.CreateCustomerRequest;
import com.example.restaurant_reservation_system.dto.response.CustomerResponse;
import com.example.restaurant_reservation_system.service.CustomerService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/customers")
public class CustomerController {

    private final CustomerService customerService;

    public CustomerController(CustomerService customerService) {
        this.customerService = customerService;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public CustomerResponse createCustomer(@Valid @RequestBody CreateCustomerRequest request) {
        var customer = customerService.registerCustomer(
                request.fullName(),
                request.email(),
                request.phoneNumber()
        );
        return CustomerResponse.fromEntity(customer);
    }

    @GetMapping("/{id}")
    public CustomerResponse getCustomer(@PathVariable Long id) {
        var customer = customerService.getCustomerById(id);
        return CustomerResponse.fromEntity(customer);
    }
}