package com.restaurant.reservationapi.controller;

import com.restaurant.reservationapi.dto.request.CreateCustomerRequest;
import com.restaurant.reservationapi.dto.response.CustomerResponse;
import com.restaurant.reservationapi.dto.response.ReservationResponse;
import com.restaurant.reservationapi.service.CustomerService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import jakarta.validation.Valid;
import java.util.List;

@RestController
@RequestMapping("/api/customers")
public class CustomerController {

    private final CustomerService customerService;

    // Constructor-based dependency injection for better testability and
    // immutability
    public CustomerController(CustomerService customerService) {
        this.customerService = customerService;
    }

    /**
     * Registers a new customer in the system.
     * Endpoint: POST /api/customers
     *
     * @param request The DTO containing the new customer's details (name, email,
     *                phone).
     *                Validated using @Valid to ensure data integrity.
     * @return A ResponseEntity containing the created customer data and HTTP status
     *         201 (Created).
     */
    @PostMapping
    public ResponseEntity<CustomerResponse> registerCustomer(@Valid @RequestBody CreateCustomerRequest request) {
        return new ResponseEntity<>(customerService.registerNewCustomer(request), HttpStatus.CREATED);
    }

    /**
     * Retrieves the reservation history for a specific customer.
     * Endpoint: GET /api/customers/{id}/reservations
     *
     * @param id The unique identifier of the customer.
     * @return A ResponseEntity containing a list of reservation details and HTTP
     *         status 200 (OK).
     */
    @GetMapping("/{id}/reservations")
    public ResponseEntity<List<ReservationResponse>> getCustomerHistory(@PathVariable Long id) {
        return ResponseEntity.ok(customerService.getReservationHistory(id));
    }
}