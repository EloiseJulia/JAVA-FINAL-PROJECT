package com.resturant.reservation_api.controller;

import com.resturant.reservation_api.dto.request.CreateReservationRequest;
import com.resturant.reservation_api.dto.request.UpdateReservationRequest;
import com.resturant.reservation_api.dto.response.ReservationResponse;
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
@RequestMapping("/api/reservations")
@Tag(name = "Reservation Management", description = "APIs for managing restaurant reservations")
public class ReservationController {

    private final ReservationService reservationService;

    public ReservationController(ReservationService reservationService) {
        this.reservationService = reservationService;
    }

    /**
     * Get all reservations
     */
    @GetMapping
    @Operation(summary = "Get all reservations", description = "Retrieve a list of all reservations")
    @ApiResponse(responseCode = "200", description = "Successfully retrieved list of reservations",
            content = @Content(mediaType = "application/json",
                    schema = @Schema(implementation = ReservationResponse.class)))
    public ResponseEntity<List<ReservationResponse>> getAllReservations() {
        List<ReservationResponse> reservations = reservationService.getAllReservations();
        return ResponseEntity.ok(reservations);
    }

    /**
     * Get reservation details by ID
     */
    @GetMapping("/{id}")
    @Operation(summary = "Get reservation by ID", description = "Retrieve detailed information about a specific reservation")
    @Parameter(name = "id", description = "Reservation ID", required = true)
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Successfully retrieved reservation",
                content = @Content(mediaType = "application/json",
                        schema = @Schema(implementation = ReservationResponse.class))),
        @ApiResponse(responseCode = "404", description = "Reservation not found")
    })
    public ResponseEntity<ReservationResponse> getReservationById(@PathVariable Long id) {
        ReservationResponse reservation = reservationService.getReservationById(id);
        return ResponseEntity.ok(reservation);
    }

    /**
     * Create reservation
     */
    @PostMapping
    @Operation(summary = "Create a new reservation", description = "Create a new restaurant reservation")
    @io.swagger.v3.oas.annotations.parameters.RequestBody(description = "Reservation creation request",
            required = true,
            content = @Content(mediaType = "application/json",
                    schema = @Schema(implementation = CreateReservationRequest.class)))
    @ApiResponses({
        @ApiResponse(responseCode = "201", description = "Reservation created successfully",
                content = @Content(mediaType = "application/json",
                        schema = @Schema(implementation = ReservationResponse.class))),
        @ApiResponse(responseCode = "400", description = "Invalid input data"),
        @ApiResponse(responseCode = "409", description = "Reservation conflict (double booking, capacity exceeded, etc.)")
    })
    public ResponseEntity<ReservationResponse> createReservation(
            @Valid @RequestBody CreateReservationRequest request) {
        ReservationResponse reservation = reservationService.createReservation(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(reservation);
    }

    /**
     * Update reservation
     */
    @PutMapping("/{id}")
    @Operation(summary = "Update reservation", description = "Update an existing reservation")
    @Parameter(name = "id", description = "Reservation ID", required = true)
    @io.swagger.v3.oas.annotations.parameters.RequestBody(description = "Reservation update request",
            required = true,
            content = @Content(mediaType = "application/json",
                    schema = @Schema(implementation = UpdateReservationRequest.class)))
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Reservation updated successfully",
                content = @Content(mediaType = "application/json",
                        schema = @Schema(implementation = ReservationResponse.class))),
        @ApiResponse(responseCode = "400", description = "Invalid input data"),
        @ApiResponse(responseCode = "404", description = "Reservation not found"),
        @ApiResponse(responseCode = "409", description = "Reservation conflict")
    })
    public ResponseEntity<ReservationResponse> updateReservation(
            @PathVariable Long id,
            @Valid @RequestBody UpdateReservationRequest request) {
        ReservationResponse reservation = reservationService.updateReservation(id, request);
        return ResponseEntity.ok(reservation);
    }

    /**
     * Cancel reservation
     */
    @DeleteMapping("/{id}")
    @Operation(summary = "Cancel reservation", description = "Cancel an existing reservation")
    @Parameter(name = "id", description = "Reservation ID", required = true)
    @ApiResponses({
        @ApiResponse(responseCode = "204", description = "Reservation cancelled successfully"),
        @ApiResponse(responseCode = "404", description = "Reservation not found"),
        @ApiResponse(responseCode = "409", description = "Cannot cancel reservation in current status")
    })
    public ResponseEntity<Void> cancelReservation(@PathVariable Long id) {
        reservationService.cancelReservation(id);
        return ResponseEntity.noContent().build();
    }

    /**
     * Confirm reservation
     */
    @PutMapping("/{id}/confirm")
    @Operation(summary = "Confirm reservation", description = "Mark a reservation as confirmed")
    @Parameter(name = "id", description = "Reservation ID", required = true)
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Reservation confirmed successfully",
                content = @Content(mediaType = "application/json",
                        schema = @Schema(implementation = ReservationResponse.class))),
        @ApiResponse(responseCode = "404", description = "Reservation not found"),
        @ApiResponse(responseCode = "409", description = "Cannot confirm reservation in current status")
    })
    public ResponseEntity<ReservationResponse> confirmReservation(@PathVariable Long id) {
        ReservationResponse reservation = reservationService.confirmReservation(id);
        return ResponseEntity.ok(reservation);
    }

    /**
     * Complete reservation
     */
    @PutMapping("/{id}/complete")
    @Operation(summary = "Complete reservation", description = "Mark a reservation as completed")
    @Parameter(name = "id", description = "Reservation ID", required = true)
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Reservation completed successfully",
                content = @Content(mediaType = "application/json",
                        schema = @Schema(implementation = ReservationResponse.class))),
        @ApiResponse(responseCode = "404", description = "Reservation not found"),
        @ApiResponse(responseCode = "409", description = "Cannot complete reservation in current status")
    })
    public ResponseEntity<ReservationResponse> completeReservation(@PathVariable Long id) {
        ReservationResponse reservation = reservationService.completeReservation(id);
        return ResponseEntity.ok(reservation);
    }

    /**
     * Mark as no-show
     */
    @PutMapping("/{id}/no-show")
    @Operation(summary = "Mark reservation as no-show", description = "Mark a reservation as no-show")
    @Parameter(name = "id", description = "Reservation ID", required = true)
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Reservation marked as no-show successfully",
                content = @Content(mediaType = "application/json",
                        schema = @Schema(implementation = ReservationResponse.class))),
        @ApiResponse(responseCode = "404", description = "Reservation not found"),
        @ApiResponse(responseCode = "409", description = "Cannot mark reservation as no-show in current status")
    })
    public ResponseEntity<ReservationResponse> markAsNoShow(@PathVariable Long id) {
        ReservationResponse reservation = reservationService.markAsNoShow(id);
        return ResponseEntity.ok(reservation);
    }

    /**
     * Get all restaurant reservations
     */
    @GetMapping("/restaurant/{restaurantId}")
    @Operation(summary = "Get restaurant reservations", description = "Retrieve all reservations for a specific restaurant")
    @Parameter(name = "restaurantId", description = "Restaurant ID", required = true)
    @ApiResponse(responseCode = "200", description = "Successfully retrieved restaurant reservations",
            content = @Content(mediaType = "application/json",
                    schema = @Schema(implementation = ReservationResponse.class)))
    public ResponseEntity<List<ReservationResponse>> getRestaurantReservations(
            @PathVariable Long restaurantId) {
        List<ReservationResponse> reservations = reservationService.getRestaurantReservations(restaurantId);
        return ResponseEntity.ok(reservations);
    }
}