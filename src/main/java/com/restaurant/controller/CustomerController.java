package com.restaurant.controller;

import com.restaurant.dto.request.CreateCustomerRequest;
import com.restaurant.dto.response.CustomerSummaryResponse;
import com.restaurant.dto.response.ReservationResponse;
import com.restaurant.service.CustomerService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/customers")
public class CustomerController {

    private final CustomerService customerService;

    public CustomerController(CustomerService customerService) {
        this.customerService = customerService;
    }

    // 1. Functional Requirement: Register a New Customer
    @PostMapping
    public ResponseEntity<CustomerSummaryResponse> registerCustomer(
            @Valid @RequestBody CreateCustomerRequest request) {

        CustomerSummaryResponse response = customerService.registerCustomer(request);
        return new ResponseEntity<>(response, HttpStatus.CREATED);
    }

    // 2. Functional Requirement: View Customer Profile
    @GetMapping("/{id}")
    public ResponseEntity<CustomerSummaryResponse> getCustomerById(@PathVariable Long id) {
        CustomerSummaryResponse response = customerService.getCustomerById(id);
        return ResponseEntity.ok(response);
    }

    // 3. Functional Requirement: View Reservation History
    @GetMapping("/{id}/reservations")
    public ResponseEntity<List<ReservationResponse>> getCustomerReservationHistory(@PathVariable Long id) {
        List<ReservationResponse> history = customerService.getCustomerReservationHistory(id);
        return ResponseEntity.ok(history);
    }
}