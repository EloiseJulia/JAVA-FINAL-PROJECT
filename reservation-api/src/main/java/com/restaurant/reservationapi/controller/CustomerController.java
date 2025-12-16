package com.restaurant.reservationapi.controller;

import com.restaurant.reservationapi.dto.request.CustomerRegistrationRequestDTO;
import com.restaurant.reservationapi.dto.response.CustomerResponseDTO;
import com.restaurant.reservationapi.dto.response.ReservationResponseDTO;
import com.restaurant.reservationapi.service.CustomerService;
import com.restaurant.reservationapi.service.ReservationService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@Tag(name = "Customers", description = "Customer management APIs")
@RestController
@RequestMapping("/api/customers")
@RequiredArgsConstructor
public class CustomerController {

    private final CustomerService customerService;
    private final ReservationService reservationService;

    @Operation(
            summary = "Register a new customer",
            description = "Create a new customer account. Email must be unique."
    )
    @ApiResponses(value = {
            @ApiResponse(responseCode = "201", description = "Customer successfully registered"),
            @ApiResponse(responseCode = "400", description = "Validation error (invalid email, missing fields)"),
            @ApiResponse(responseCode = "409", description = "Email already registered")
    })
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public CustomerResponseDTO registerCustomer(@Valid @RequestBody CustomerRegistrationRequestDTO request) {
        return customerService.registerCustomer(request);
    }

    @Operation(summary = "Get customer by ID", description = "Retrieve customer profile information")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Customer found"),
            @ApiResponse(responseCode = "404", description = "Customer not found")
    })
    @GetMapping("/{id}")
    @PreAuthorize("hasRole('CUSTOMER')")
    public CustomerResponseDTO getCustomer(
            @Parameter(description = "Customer ID", required = true, example = "1")
            @PathVariable Long id,
            @AuthenticationPrincipal UserDetails userDetails) {
        customerService.assertCustomerMatchesId(id, userDetails.getUsername());
        return customerService.getCustomer(id);
    }

    @Operation(
            summary = "Get customer reservation history",
            description = "Retrieve all reservations for a specific customer, ordered by reservation time (newest first)"
    )
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Reservations retrieved successfully"),
            @ApiResponse(responseCode = "404", description = "Customer not found")
    })
    @GetMapping("/{id}/reservations")
    @PreAuthorize("hasRole('CUSTOMER')")
    public List<ReservationResponseDTO> getCustomerReservations(
            @Parameter(description = "Customer ID", required = true, example = "1")
            @PathVariable Long id,
            @AuthenticationPrincipal UserDetails userDetails) {
        customerService.assertCustomerMatchesId(id, userDetails.getUsername());
        return reservationService.getReservationsForCustomer(id);
    }
}
