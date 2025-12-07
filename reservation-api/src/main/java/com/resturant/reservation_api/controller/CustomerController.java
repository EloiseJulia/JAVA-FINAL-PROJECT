package com.resturant.reservation_api.controller;

import com.resturant.reservation_api.dto.request.CreateCustomerRequest;
import com.resturant.reservation_api.dto.request.UpdateCustomerRequest;
import com.resturant.reservation_api.dto.response.CustomerResponse;
import com.resturant.reservation_api.dto.response.ReservationResponse;
import com.resturant.reservation_api.service.CustomerService;
import com.resturant.reservation_api.service.ReservationService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/customers")
@Tag(name = "Customer Management", description = "APIs for managing customers")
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
    @Operation(summary = "Get all customers", description = "Retrieve a list of all registered customers")
    @ApiResponse(responseCode = "200", description = "Successfully retrieved list of customers",
            content = @Content(mediaType = "application/json",
                    schema = @Schema(implementation = CustomerResponse.class)))
    public ResponseEntity<List<CustomerResponse>> getAllCustomers() {
        List<CustomerResponse> customers = customerService.getAllCustomers();
        return ResponseEntity.ok(customers);
    }

    /**
     * Get customer details by ID
     */
    @GetMapping("/{id}")
    @Operation(summary = "Get customer by ID", description = "Retrieve detailed information about a specific customer")
    @Parameter(name = "id", description = "Customer ID", required = true)
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Successfully retrieved customer",
                content = @Content(mediaType = "application/json",
                        schema = @Schema(implementation = CustomerResponse.class))),
        @ApiResponse(responseCode = "404", description = "Customer not found")
    })
    public ResponseEntity<CustomerResponse> getCustomerById(@PathVariable Long id) {
        CustomerResponse customer = customerService.getCustomerById(id);
        return ResponseEntity.ok(customer);
    }

    /**
     * Create customer
     */
    @PostMapping
    @Operation(summary = "Create a new customer", description = "Register a new customer in the system")
    @io.swagger.v3.oas.annotations.parameters.RequestBody(description = "Customer creation request",
            required = true,
            content = @Content(mediaType = "application/json",
                    schema = @Schema(implementation = CreateCustomerRequest.class)))
    @ApiResponses({
        @ApiResponse(responseCode = "201", description = "Customer created successfully",
                content = @Content(mediaType = "application/json",
                        schema = @Schema(implementation = CustomerResponse.class))),
        @ApiResponse(responseCode = "400", description = "Invalid input data")
    })
    public ResponseEntity<CustomerResponse> createCustomer(
            @Valid @RequestBody CreateCustomerRequest request) {
        CustomerResponse customer = customerService.createCustomer(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(customer);
    }

    /**
     * Update customer
     */
    @PutMapping("/{id}")
    @Operation(summary = "Update customer information", description = "Update an existing customer's information")
    @Parameter(name = "id", description = "Customer ID", required = true)
    @io.swagger.v3.oas.annotations.parameters.RequestBody(description = "Customer update request",
            required = true,
            content = @Content(mediaType = "application/json",
                    schema = @Schema(implementation = UpdateCustomerRequest.class)))
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Customer updated successfully",
                content = @Content(mediaType = "application/json",
                        schema = @Schema(implementation = CustomerResponse.class))),
        @ApiResponse(responseCode = "400", description = "Invalid input data"),
        @ApiResponse(responseCode = "404", description = "Customer not found")
    })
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
    @Operation(summary = "Delete customer", description = "Remove a customer from the system")
    @Parameter(name = "id", description = "Customer ID", required = true)
    @ApiResponses({
        @ApiResponse(responseCode = "204", description = "Customer deleted successfully"),
        @ApiResponse(responseCode = "404", description = "Customer not found")
    })
    public ResponseEntity<Void> deleteCustomer(@PathVariable Long id) {
        customerService.deleteCustomer(id);
        return ResponseEntity.noContent().build();
    }

    /**
     * Search customers
     */
    @GetMapping("/search")
    @Operation(summary = "Search customers by name", description = "Find customers whose names contain the specified search term")
    @Parameter(name = "name", description = "Search term for customer name", required = true)
    @ApiResponse(responseCode = "200", description = "Successfully retrieved matching customers",
            content = @Content(mediaType = "application/json",
                    schema = @Schema(implementation = CustomerResponse.class)))
    public ResponseEntity<List<CustomerResponse>> searchCustomers(
            @RequestParam String name) {
        List<CustomerResponse> customers = customerService.searchCustomers(name);
        return ResponseEntity.ok(customers);
    }

    /**
     * Get customer by email
     */
    @GetMapping("/by-email")
    @Operation(summary = "Get customer by email", description = "Retrieve customer information by email address")
    @Parameter(name = "email", description = "Customer email", required = true)
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Successfully retrieved customer",
                content = @Content(mediaType = "application/json",
                        schema = @Schema(implementation = CustomerResponse.class))),
        @ApiResponse(responseCode = "404", description = "Customer not found")
    })
    public ResponseEntity<CustomerResponse> getCustomerByEmail(
            @RequestParam String email) {
        CustomerResponse customer = customerService.getCustomerByEmail(email);
        return ResponseEntity.ok(customer);
    }

    /**
     * Get customer by phone
     */
    @GetMapping("/by-phone")
    @Operation(summary = "Get customer by phone", description = "Retrieve customer information by phone number")
    @Parameter(name = "phone", description = "Customer phone number", required = true)
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Successfully retrieved customer",
                content = @Content(mediaType = "application/json",
                        schema = @Schema(implementation = CustomerResponse.class))),
        @ApiResponse(responseCode = "404", description = "Customer not found")
    })
    public ResponseEntity<CustomerResponse> getCustomerByPhone(
            @RequestParam String phone) {
        CustomerResponse customer = customerService.getCustomerByPhone(phone);
        return ResponseEntity.ok(customer);
    }

    /**
     * Get all customer reservations
     */
    @GetMapping("/{id}/reservations")
    @Operation(summary = "Get customer reservations", description = "Retrieve all reservations made by a specific customer")
    @Parameter(name = "id", description = "Customer ID", required = true)
    @ApiResponse(responseCode = "200", description = "Successfully retrieved customer reservations",
            content = @Content(mediaType = "application/json",
                    schema = @Schema(implementation = ReservationResponse.class)))
    public ResponseEntity<List<ReservationResponse>> getCustomerReservations(
            @PathVariable Long id) {
        List<ReservationResponse> reservations = reservationService.getCustomerReservations(id);
        return ResponseEntity.ok(reservations);
    }
}