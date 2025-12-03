package com.restaurant.reservation.controller;

import com.restaurant.reservation.dto.CustomerRequest;
import com.restaurant.reservation.dto.CustomerResponse;
import com.restaurant.reservation.dto.ReservationResponse;
import com.restaurant.reservation.service.CustomerService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/customers") // RESTful URL
public class CustomerController {

    private final CustomerService customerService;

    // 构造器注入
    public CustomerController(CustomerService customerService) {
        this.customerService = customerService;
    }

    // 1. 注册新顾客 (POST /api/customers)
    // 预期状态码: 201 Created
    @PostMapping
    public ResponseEntity<CustomerResponse> registerCustomer(@Valid @RequestBody CustomerRequest request) {
        // 委托给 Service 层处理注册和业务规则 (Email唯一性)
        CustomerResponse response = customerService.registerCustomer(request);
        return new ResponseEntity<>(response, HttpStatus.CREATED); // 201 Created
    }

    // 2. 查询单个顾客详情 (GET /api/customers/{id})
    // 预期状态码: 200 OK 或 404 Not Found
    // 这是修复测试 2.3 404 错误所新增的端点。
    @GetMapping("/{id}")
    public ResponseEntity<CustomerResponse> getCustomerById(@PathVariable Long id) {
        // 委托给 Service 层查询
        CustomerResponse response = customerService.getCustomerById(id);
        return ResponseEntity.ok(response); // 200 OK
    }

    // 3. 查询顾客的历史订单 (GET /api/customers/{id}/reservations)
    // 预期状态码: 200 OK
    @GetMapping("/{id}/reservations")
    public ResponseEntity<List<ReservationResponse>> getCustomerReservations(@PathVariable Long id) {
        // 委托给 Service 层查询历史订单
        List<ReservationResponse> reservations = customerService.getCustomerReservations(id);
        return ResponseEntity.ok(reservations); // 200 OK
    }
}