package com.resturant.reservation_api.controller;

import com.resturant.reservation_api.dto.request.CreateCustomerRequest;
import com.resturant.reservation_api.dto.request.UpdateCustomerRequest;
import com.resturant.reservation_api.dto.response.CustomerResponse;
import com.resturant.reservation_api.dto.response.ReservationResponse;
import com.resturant.reservation_api.service.CustomerService;
import com.resturant.reservation_api.service.ReservationService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/customers")
public class CustomerController {

    private final CustomerService customerService;
    private final ReservationService reservationService;

    public CustomerController(CustomerService customerService,
                              ReservationService reservationService) {
        this.customerService = customerService;
        this.reservationService = reservationService;
    }

    /**
     * Get all customers
     */
    @GetMapping
    public ResponseEntity<List<CustomerResponse>> getAllCustomers() {
        List<CustomerResponse> customers = customerService.getAllCustomers();
        return ResponseEntity.ok(customers);
    }

    /**
     * Get customer details by ID
     */
    @GetMapping("/{id}")
    public ResponseEntity<CustomerResponse> getCustomerById(@PathVariable Long id) {
        CustomerResponse customer = customerService.getCustomerById(id);
        return ResponseEntity.ok(customer);
    }

    /**
     * Create customer
     */
    @PostMapping
    public ResponseEntity<CustomerResponse> createCustomer(
            @Valid @RequestBody CreateCustomerRequest request) {
        CustomerResponse customer = customerService.createCustomer(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(customer);
    }

    /**
     * Update customer
     */
    @PutMapping("/{id}")
    public ResponseEntity<CustomerResponse> updateCustomer(
            @PathVariable Long id,
            @Valid @RequestBody UpdateCustomerRequest request) {
        CustomerResponse customer = customerService.updateCustomer(id, request);
        return ResponseEntity.ok(customer);
    }

    /**
     * Delete customer
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteCustomer(@PathVariable Long id) {
        customerService.deleteCustomer(id);
        return ResponseEntity.noContent().build();
    }

    /**
     * Search customers
     */
    @GetMapping("/search")
    public ResponseEntity<List<CustomerResponse>> searchCustomers(
            @RequestParam String name) {
        List<CustomerResponse> customers = customerService.searchCustomers(name);
        return ResponseEntity.ok(customers);
    }

    /**
     * Get customer by email
     */
    @GetMapping("/by-email")
    public ResponseEntity<CustomerResponse> getCustomerByEmail(
            @RequestParam String email) {
        CustomerResponse customer = customerService.getCustomerByEmail(email);
        return ResponseEntity.ok(customer);
    }

    /**
     * Get customer by phone
     */
    @GetMapping("/by-phone")
    public ResponseEntity<CustomerResponse> getCustomerByPhone(
            @RequestParam String phone) {
        CustomerResponse customer = customerService.getCustomerByPhone(phone);
        return ResponseEntity.ok(customer);
    }

    /**
     * Get all customer reservations
     */
    @GetMapping("/{id}/reservations")
    public ResponseEntity<List<ReservationResponse>> getCustomerReservations(
            @PathVariable Long id) {
        List<ReservationResponse> reservations = reservationService.getCustomerReservations(id);
        return ResponseEntity.ok(reservations);
    }
}
