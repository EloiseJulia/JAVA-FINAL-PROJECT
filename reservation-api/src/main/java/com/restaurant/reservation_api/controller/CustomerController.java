package com.restaurant.reservation_api.controller;

import com.restaurant.reservation_api.dto.request.CustomerRegisterRequest;
import com.restaurant.reservation_api.entity.Customer;
import com.restaurant.reservation_api.service.CustomerService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/customers")
public class CustomerController {

    private final CustomerService customerService;

    public CustomerController(CustomerService customerService) {
        this.customerService = customerService;
    }

    // 1. 注册新用户
    // POST http://localhost:8080/api/customers
    @PostMapping
    public ResponseEntity<Customer> registerCustomer(@Valid @RequestBody CustomerRegisterRequest request) {
        Customer newCustomer = customerService.registerCustomer(request);
        // 返回 201 Created 状态码 (标准 RESTful 规范)
        return ResponseEntity.status(HttpStatus.CREATED).body(newCustomer);
    }

    // 2. 查询用户详情
    // GET http://localhost:8080/api/customers/1
    @GetMapping("/{id}")
    public ResponseEntity<Customer> getCustomerById(@PathVariable Long id) {
        Customer customer = customerService.getCustomerById(id);
        return ResponseEntity.ok(customer);
    }
}