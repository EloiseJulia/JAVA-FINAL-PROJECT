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

// Customer controller: handles customer registration, profile view, and reservation history (requires auth and permissions)
@RestController
@RequestMapping("/api/customers")
public class CustomerController {

    private final CustomerService customerService;
    private final ReservationService reservationService;

    public CustomerController(CustomerService customerService, ReservationService reservationService) {
        this.customerService = customerService;
        this.reservationService = reservationService;
    }

    // Register new customer (admin only, does not create user account)
    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<CustomerResponse> registerCustomer(@Valid @RequestBody CustomerRequest request) {
        CustomerResponse response = customerService.registerCustomer(request);
        return new ResponseEntity<>(response, HttpStatus.CREATED);
    }

    // Get customer profile (ADMIN/MANAGER can view any, user can only view own)
    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN','MANAGER') or #id == principal.customerId")
    public ResponseEntity<CustomerResponse> getCustomerProfile(@PathVariable Long id) {
        CustomerResponse response = customerService.getCustomerProfile(id);
        return ResponseEntity.ok(response);
    }

    // Get all reservation history for customer (ADMIN/MANAGER can view any, user can only view own)
    @GetMapping("/{id}/reservations")
    @PreAuthorize("hasAnyRole('ADMIN','MANAGER') or #id == principal.customerId")
    public ResponseEntity<List<ReservationResponse>> getCustomerReservations(@PathVariable Long id) {
        List<ReservationResponse> responses = reservationService.getCustomerReservationHistory(id);
        return ResponseEntity.ok(responses);
    }
}