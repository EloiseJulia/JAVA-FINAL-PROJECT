package com.restaurant.reservation.controller;

import com.restaurant.reservation.dto.request.CreateCustomerRequest;
import com.restaurant.reservation.dto.response.CustomerResponse;
import com.restaurant.reservation.dto.response.ReservationResponse;
import com.restaurant.reservation.service.CustomerService;
import jakarta.validation.Valid;
import java.util.List;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/customers")
public class CustomerController {

    private final CustomerService customerService;

    public CustomerController(CustomerService customerService) {
        this.customerService = customerService;
    }

    @PostMapping
    public ResponseEntity<CustomerResponse> create(@Valid @RequestBody CreateCustomerRequest request) {
        CustomerResponse response = customerService.createCustomer(request);
        return ResponseEntity.status(201).body(response);
    }

    @GetMapping("/{id}")
    public CustomerResponse get(@PathVariable Long id) {
        return customerService.getCustomer(id);
    }

    @GetMapping("/{id}/reservations")
    public List<ReservationResponse> history(@PathVariable Long id) {
        return customerService.getReservationHistory(id);
    }
}
