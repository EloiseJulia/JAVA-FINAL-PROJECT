// src/main/java/com/example/reservation_api/controller/CustomerController.java

package com.example.reservation_api.controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.example.reservation_api.dto.request.CustomerRequest;
import com.example.reservation_api.dto.response.CustomerResponse;
import com.example.reservation_api.service.CustomerService;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/v1/customers") // 路径是 /api/v1/customers
@RequiredArgsConstructor
public class CustomerController {

    private final CustomerService customerService;

    // POST /api/v1/customers - 创建客户
    @PostMapping
    public ResponseEntity<CustomerResponse> createCustomer(@Valid @RequestBody CustomerRequest request) {
        CustomerResponse response = customerService.createCustomer(request);
        // HTTP 201 Created 状态码
        return new ResponseEntity<>(response, HttpStatus.CREATED);
    }

    // GET /api/v1/customers - 查询所有客户
    @GetMapping
    public ResponseEntity<List<CustomerResponse>> getAllCustomers() {
        List<CustomerResponse> customers = customerService.getAllCustomers();
        // HTTP 200 OK 状态码
        return ResponseEntity.ok(customers);
    }

    // GET /api/v1/customers/{id} - 查询单个客户详情
    @GetMapping("/{id}")
    public ResponseEntity<CustomerResponse> getCustomerById(@PathVariable Long id) {
        // Service 层会抛出 NoSuchElementException，GlobalExceptionHandler 会将其转换为 404
        CustomerResponse response = customerService.getCustomerById(id);
        return ResponseEntity.ok(response);
    }
}