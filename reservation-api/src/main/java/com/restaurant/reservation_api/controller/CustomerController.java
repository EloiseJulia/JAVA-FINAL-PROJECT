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

/**
 * REST controller for customer management endpoints.
 * Handles customer registration, profile viewing, and reservation history.
 * All endpoints require authentication and role-based authorization.
 */
@RestController
@RequestMapping("/api/customers")
public class CustomerController {

    private final CustomerService customerService;
    private final ReservationService reservationService;

    public CustomerController(CustomerService customerService, ReservationService reservationService) {
        this.customerService = customerService;
        this.reservationService = reservationService;
    }

    /**
     * Register a new customer (without creating a user account).
     * Requires ADMIN role only.
     * Note: User registration with customer profile is handled by AuthController.register.
     * 
     * @param request Customer registration request
     * @return Created customer details
     */
    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<CustomerResponse> registerCustomer(@Valid @RequestBody CustomerRequest request) {
        CustomerResponse response = customerService.registerCustomer(request);
        return new ResponseEntity<>(response, HttpStatus.CREATED);
    }

    /**
     * Get customer profile information.
     * Requires ADMIN, MANAGER role, or the customer must be viewing their own profile.
     * MANAGER can view any customer profile within their restaurant.
     * 
     * @param id Customer ID
     * @return Customer profile details
     */
    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN','MANAGER') or #id == principal.customerId")
    public ResponseEntity<CustomerResponse> getCustomerProfile(@PathVariable Long id) {
        CustomerResponse response = customerService.getCustomerProfile(id);
        return ResponseEntity.ok(response);
    }

    /**
     * Get all reservations for a specific customer.
     * Requires ADMIN, MANAGER role, or the customer must be viewing their own reservations.
     * MANAGER can only view reservations for customers within their restaurant.
     * 
     * @param id Customer ID
     * @return List of customer's reservations
     */
    @GetMapping("/{id}/reservations")
    @PreAuthorize("hasAnyRole('ADMIN','MANAGER') or #id == principal.customerId")
    public ResponseEntity<List<ReservationResponse>> getCustomerReservations(@PathVariable Long id) {
        List<ReservationResponse> responses = reservationService.getCustomerReservationHistory(id);
        return ResponseEntity.ok(responses);
    }
}