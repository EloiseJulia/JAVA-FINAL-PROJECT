package com.restaurant.reservation_api.controller;

import com.restaurant.reservation_api.dto.request.CustomerRequest;
import com.restaurant.reservation_api.dto.response.CustomerResponse;
import com.restaurant.reservation_api.dto.response.ReservationResponse;
import com.restaurant.reservation_api.service.CustomerService;
import com.restaurant.reservation_api.service.ReservationService;
import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import jakarta.validation.Valid;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

// 客户管理控制器：处理客户注册、资料查看和预订历史（需要认证和权限控制）
@RestController
@RequestMapping("/api/customers")
public class CustomerController {

    private final CustomerService customerService;
    private final ReservationService reservationService;

    public CustomerController(CustomerService customerService, ReservationService reservationService) {
        this.customerService = customerService;
        this.reservationService = reservationService;
    }

    // 注册新客户（仅管理员操作，不创建用户账户）
    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<CustomerResponse> registerCustomer(@Valid @RequestBody CustomerRequest request) {
        CustomerResponse response = customerService.registerCustomer(request);
        return new ResponseEntity<>(response, HttpStatus.CREATED);
    }

    // 获取客户资料（ADMIN/MANAGER 可查看任何客户，用户只能查看自己的）
    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN','MANAGER') or #id == principal.customerId")
    public ResponseEntity<CustomerResponse> getCustomerProfile(@PathVariable Long id) {
        CustomerResponse response = customerService.getCustomerProfile(id);
        return ResponseEntity.ok(response);
    }

    // 获取客户的所有预订历史（ADMIN/MANAGER 可查看任何客户，用户只能查看自己的）
    @GetMapping("/{id}/reservations")
    @PreAuthorize("hasAnyRole('ADMIN','MANAGER') or #id == principal.customerId")
    public ResponseEntity<List<ReservationResponse>> getCustomerReservations(@PathVariable Long id) {
        List<ReservationResponse> responses = reservationService.getCustomerReservationHistory(id);
        return ResponseEntity.ok(responses);
    }
}