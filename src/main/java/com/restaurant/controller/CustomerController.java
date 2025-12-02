package com.restaurant.controller;

import com.restaurant.model.dto.request.CreateCustomerRequest;
import com.restaurant.model.dto.response.CustomerResponse;
import com.restaurant.model.dto.response.CustomerSummaryResponse;
import com.restaurant.model.dto.response.SuccessResponse;
import com.restaurant.service.CustomerService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Slf4j
@RestController
@RequestMapping("/api/customers")
@RequiredArgsConstructor
public class CustomerController {

    private final CustomerService customerService;

    /**
     * 注册新顾客
     * POST /api/customers
     */
    @PostMapping
    public ResponseEntity<SuccessResponse<CustomerResponse>> createCustomer(
            @Valid @RequestBody CreateCustomerRequest request) {
        log.info("POST /api/customers - Creating new customer: {}", request.getEmail());
        CustomerResponse customer = customerService.createCustomer(request);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(SuccessResponse.of("Customer registered successfully", customer));
    }

    /**
     * 获取顾客详情
     * GET /api/customers/{id}
     */
    @GetMapping("/{id}")
    public ResponseEntity<SuccessResponse<CustomerResponse>> getCustomerById(@PathVariable Long id) {
        log.info("GET /api/customers/{} - Fetching customer details", id);
        CustomerResponse customer = customerService.getCustomerById(id);
        return ResponseEntity.ok(SuccessResponse.of("Customer retrieved successfully", customer));
    }

    /**
     * 根据邮箱获取顾客
     * GET /api/customers/email/{email}
     */
    @GetMapping("/email/{email}")
    public ResponseEntity<SuccessResponse<CustomerResponse>> getCustomerByEmail(@PathVariable String email) {
        log.info("GET /api/customers/email/{} - Fetching customer by email", email);
        CustomerResponse customer = customerService.getCustomerByEmail(email);
        return ResponseEntity.ok(SuccessResponse.of("Customer retrieved successfully", customer));
    }

    /**
     * 获取所有顾客
     * GET /api/customers
     */
    @GetMapping
    public ResponseEntity<SuccessResponse<List<CustomerSummaryResponse>>> getAllCustomers() {
        log.info("GET /api/customers - Fetching all customers");
        List<CustomerSummaryResponse> customers = customerService.getAllCustomers();
        return ResponseEntity.ok(SuccessResponse.of("Customers retrieved successfully", customers));
    }

    /**
     * 搜索顾客
     * GET /api/customers/search?name={name}
     */
    @GetMapping("/search")
    public ResponseEntity<SuccessResponse<List<CustomerSummaryResponse>>> searchCustomers(
            @RequestParam String name) {
        log.info("GET /api/customers/search?name={} - Searching customers", name);
        List<CustomerSummaryResponse> customers = customerService.searchCustomers(name);
        return ResponseEntity.ok(SuccessResponse.of("Customers found", customers));
    }
}
