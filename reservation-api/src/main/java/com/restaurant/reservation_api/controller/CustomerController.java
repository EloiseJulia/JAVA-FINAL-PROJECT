package com.restaurant.reservation_api.controller;

import com.restaurant.reservation_api.dto.request.CustomerRequestDto;
import com.restaurant.reservation_api.dto.response.CustomerResponseDto;
import com.restaurant.reservation_api.dto.response.ReservationResponseDto;
import com.restaurant.reservation_api.service.CustomerService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/customers")
public class CustomerController {

    @Autowired
    private CustomerService customerService;

    @PostMapping
    public ResponseEntity<CustomerResponseDto> createCustomer(@Valid @RequestBody CustomerRequestDto dto) {
        CustomerResponseDto response = customerService.createCustomer(dto);
        return new ResponseEntity<>(response, HttpStatus.CREATED);
    }

    @GetMapping("/{id}")
    public ResponseEntity<CustomerResponseDto> getCustomer(@PathVariable Long id) {
        CustomerResponseDto response = customerService.getCustomerById(id);
        return ResponseEntity.ok(response);
    }

    // Call customerService to retrieve reservation history
    @GetMapping("/{customerId}/reservations")
    public ResponseEntity<List<ReservationResponseDto>> getCustomerReservations(@PathVariable Long customerId) {
        List<ReservationResponseDto> reservations = customerService.getReservationHistory(customerId);
        return ResponseEntity.ok(reservations);
    }
}