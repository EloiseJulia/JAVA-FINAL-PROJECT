package com.restaurant.controller;

import com.restaurant.dto.request.CreateReservationRequest;
import com.restaurant.dto.request.CreateReservationWithAutoAssignmentRequest;
import com.restaurant.dto.response.ReservationResponse;
import com.restaurant.dto.response.SmartTimeSlotSuggestion;
import com.restaurant.service.ReservationService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/reservations")
@Tag(name = "Reservations", description = "Reservation management APIs including smart suggestions and auto-assignment")
public class ReservationController {
    
    private final ReservationService reservationService;
    
    public ReservationController(ReservationService reservationService) {
        this.reservationService = reservationService;
    }
    
    @PostMapping
    @Operation(
        summary = "Create a new reservation",
        description = "Create a reservation for a specific table. Validates capacity, opening hours, and prevents double-booking."
    )
    @ApiResponses(value = {
        @ApiResponse(responseCode = "201", description = "Reservation created successfully"),
        @ApiResponse(responseCode = "400", description = "Validation error (past time, outside hours, exceeds capacity)", content = @Content),
        @ApiResponse(responseCode = "404", description = "Table or customer not found", content = @Content),
        @ApiResponse(responseCode = "409", description = "Table already booked for this time slot", content = @Content)
    })
    @PreAuthorize("hasRole('USER') or hasRole('ADMIN')")
    public ResponseEntity<ReservationResponse> createReservation(@Valid @RequestBody CreateReservationRequest request) {
        ReservationResponse response = reservationService.createReservation(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }
    
    @GetMapping("/{id}")
    @Operation(
        summary = "Get reservation by ID",
        description = "Retrieve detailed information about a specific reservation"
    )
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Reservation found"),
        @ApiResponse(responseCode = "404", description = "Reservation not found", content = @Content)
    })
    @PreAuthorize("hasRole('USER') or hasRole('ADMIN')")
    public ResponseEntity<ReservationResponse> getReservationById(
        @Parameter(description = "Reservation ID", example = "1", required = true)
        @PathVariable Long id
    ) {
        ReservationResponse response = reservationService.getReservationById(id);
        return ResponseEntity.ok(response);
    }
    
    @PutMapping("/{id}/cancel")
    @Operation(
        summary = "Cancel a reservation",
        description = "Cancel a PENDING or CONFIRMED reservation. Cannot cancel COMPLETED reservations."
    )
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Reservation cancelled successfully"),
        @ApiResponse(responseCode = "404", description = "Reservation not found", content = @Content),
        @ApiResponse(responseCode = "409", description = "Cannot cancel completed reservation", content = @Content)
    })
    @PreAuthorize("hasRole('USER') or hasRole('ADMIN')")
    public ResponseEntity<ReservationResponse> cancelReservation(
        @Parameter(description = "Reservation ID", example = "1", required = true)
        @PathVariable Long id
    ) {
        ReservationResponse response = reservationService.cancelReservation(id);
        return ResponseEntity.ok(response);
    }
    
    @GetMapping("/customers/{customerId}")
    @Operation(
        summary = "Get customer's reservation history",
        description = "Retrieve all reservations for a specific customer"
    )
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Reservations retrieved successfully"),
        @ApiResponse(responseCode = "404", description = "Customer not found", content = @Content)
    })
    @PreAuthorize("hasRole('USER') or hasRole('ADMIN')")
    public ResponseEntity<List<ReservationResponse>> getCustomerReservations(
        @Parameter(description = "Customer ID", example = "1", required = true)
        @PathVariable Long customerId
    ) {
        List<ReservationResponse> reservations = reservationService.getCustomerReservations(customerId);
        return ResponseEntity.ok(reservations);
    }
    
    @GetMapping("/smart-suggestions")
    @Operation(
        summary = "Get smart time slot suggestions",
        description = "Get intelligent time slot recommendations based on availability and party size. Results are sorted by availability."
    )
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Suggestions retrieved successfully"),
        @ApiResponse(responseCode = "404", description = "Restaurant not found", content = @Content)
    })
    public ResponseEntity<List<SmartTimeSlotSuggestion>> getSmartTimeSlotSuggestions(
        @Parameter(description = "Restaurant ID", example = "1", required = true)
        @RequestParam Long restaurantId,
        @Parameter(description = "Date to check (YYYY-MM-DD)", example = "2025-12-15", required = true)
        @RequestParam java.time.LocalDate date,
        @Parameter(description = "Number of guests", example = "4", required = true)
        @RequestParam Integer numberOfGuests
    ) {
        List<SmartTimeSlotSuggestion> suggestions = reservationService.getSmartTimeSlotSuggestions(
            restaurantId, date, numberOfGuests
        );
        return ResponseEntity.ok(suggestions);
    }
    
    @PostMapping("/auto-assign")
    @Operation(
        summary = "Create reservation with automatic table assignment",
        description = "Create a reservation and automatically assign the best available table based on party size. Supports flexible time options."
    )
    @ApiResponses(value = {
        @ApiResponse(responseCode = "201", description = "Reservation created with auto-assigned table"),
        @ApiResponse(responseCode = "400", description = "Validation error", content = @Content),
        @ApiResponse(responseCode = "404", description = "Restaurant or customer not found", content = @Content),
        @ApiResponse(responseCode = "409", description = "No available table found", content = @Content)
    })
    @PreAuthorize("hasRole('USER') or hasRole('ADMIN')")
    public ResponseEntity<ReservationResponse> createReservationWithAutoAssignment(
        @Valid @RequestBody CreateReservationWithAutoAssignmentRequest request
    ) {
        ReservationResponse response = reservationService.createReservationWithAutoAssignment(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }
}

