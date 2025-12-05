package com.restaurant.reservation_api.controller;

import com.restaurant.reservation_api.dto.request.CreateCustomerRequest;
import com.restaurant.reservation_api.dto.response.CustomerResponse;
import com.restaurant.reservation_api.model.Customer; 
import com.restaurant.reservation_api.service.CustomerService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/customers")
public class CustomerController {
    private final CustomerService customerService;

    public CustomerController(CustomerService customerService) {
        this.customerService = customerService;
    }

    @PostMapping
    public ResponseEntity<CustomerResponse> createCustomer(
        @Valid @RequestBody CreateCustomerRequest request
    ) {
        Customer customer = customerService.createCustomer(request);
        CustomerResponse response = customerService.getCustomerProfile(customer.getId());
        return ResponseEntity.status(201).body(response);
    }

    @GetMapping("/{id}")
    public ResponseEntity<CustomerResponse> getCustomerProfile(
        @PathVariable Long id
    ) {
        CustomerResponse response = customerService.getCustomerProfile(id);
        return ResponseEntity.ok(response);
    }
}