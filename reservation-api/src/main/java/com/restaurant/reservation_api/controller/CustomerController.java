package com.restaurant.reservation_api.controller;

import com.restaurant.reservation_api.dto.request.CreateCustomerRequest;
import com.restaurant.reservation_api.dto.response.CustomerResponse;
import com.restaurant.reservation_api.service.CustomerService;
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
    public CustomerResponse getCustomer(@PathVariable("id") Long id) {
        var customer = customerService.getCustomerById(id);
        return CustomerResponse.fromEntity(customer);
    }
}