package com.restaurant.controller;

import com.restaurant.dto.request.CreateCustomerRequest;
import com.restaurant.dto.response.CustomerResponse;
import com.restaurant.mapper.SimpleMapper;
import com.restaurant.model.Customer;
import com.restaurant.service.CustomerService;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/customers")
public class CustomerController {
    private final CustomerService service;

    public CustomerController(CustomerService service) { this.service = service; }

    @PostMapping
    public ResponseEntity<CustomerResponse> create(@Validated @RequestBody CreateCustomerRequest req) {
        Customer c = service.create(req);
        return ResponseEntity.status(201).body(SimpleMapper.toCustomerResponse(c));
    }

    @GetMapping("/{id}")
    public CustomerResponse get(@PathVariable Long id) {
        return SimpleMapper.toCustomerResponse(service.findById(id));
    }
}
