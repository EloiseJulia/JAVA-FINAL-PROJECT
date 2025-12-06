package com.restaurant.reservation_api.controller;

import com.restaurant.reservation_api.dto.request.CreateReservationRequest;
import com.restaurant.reservation_api.dto.response.ReservationResponse;
import com.restaurant.reservation_api.service.ReservationService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;


@RestController
@RequestMapping("/api/reservations")
@Tag(name = "Reservation Management", description = "APIs for managing restaurant reservations")
public class ReservationController {
    
    private final ReservationService reservationService;
    

    public ReservationController(ReservationService reservationService) {
        this.reservationService = reservationService;
    }
    

    @PostMapping
    @Operation(summary = "Create a new reservation", 
               description = "Make a new reservation with all business rules validation")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "201", description = "Reservation created successfully"),
        @ApiResponse(responseCode = "400", description = "Invalid input data or business rule violation"),
        @ApiResponse(responseCode = "404", description = "Customer, restaurant, or table not found"),
        @ApiResponse(responseCode = "409", description = "Double-booking conflict")
    })
    public ResponseEntity<ReservationResponse> createReservation(
            @Valid @RequestBody CreateReservationRequest request) {
        
        ReservationResponse response = reservationService.createReservation(request);
        
        return ResponseEntity
            .status(HttpStatus.CREATED)
            .header("Location", "/api/reservations/" + response.getId())
            .body(response);
    }
    

    @GetMapping("/{id}")
    @Operation(summary = "Get reservation by ID", description = "Retrieve reservation details by its unique ID")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Reservation found"),
        @ApiResponse(responseCode = "404", description = "Reservation not found")
    })
    public ResponseEntity<ReservationResponse> getReservation(
            @Parameter(description = "Reservation ID", required = true, example = "1")
            @PathVariable Long id) {
        
        ReservationResponse response = reservationService.getReservationById(id);
        return ResponseEntity.ok(response);
    }
    

    @GetMapping("/customer/{customerId}")
    @Operation(summary = "Get customer's reservations", 
               description = "Retrieve all reservations for a specific customer")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Reservations found"),
        @ApiResponse(responseCode = "404", description = "Customer not found")
    })
    public ResponseEntity<List<ReservationResponse>> getCustomerReservations(
            @Parameter(description = "Customer ID", required = true, example = "1")
            @PathVariable Long customerId) {
        
        List<ReservationResponse> responses = reservationService.getReservationsByCustomerId(customerId);
        return ResponseEntity.ok(responses);
    }

    @PutMapping("/{id}/cancel")
    @Operation(summary = "Cancel a reservation", 
               description = "Cancel an existing reservation (only PENDING or CONFIRMED)")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Reservation cancelled successfully"),
        @ApiResponse(responseCode = "404", description = "Reservation not found"),
        @ApiResponse(responseCode = "409", description = "Cannot cancel completed or past reservation")
    })
    public ResponseEntity<ReservationResponse> cancelReservation(
            @Parameter(description = "Reservation ID", required = true, example = "1")
            @PathVariable Long id) {
        
        ReservationResponse response = reservationService.cancelReservation(id);
        return ResponseEntity.ok(response);
    }
}