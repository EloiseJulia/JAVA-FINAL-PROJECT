package com.restaurant.reservationapi.controller;

import com.restaurant.reservationapi.dto.request.ReservationRequestDTO;
import com.restaurant.reservationapi.dto.response.ReservationResponseDTO;
import com.restaurant.reservationapi.service.ReservationService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@Tag(name = "Reservations", description = "Reservation management APIs")
@RestController
@RequestMapping("/api/reservations")
@RequiredArgsConstructor
public class ReservationController {

    private final ReservationService reservationService;

    @Operation(
            summary = "Create a new reservation",
            description = """
                    Create a reservation with full business rule validation:
                    - No double-booking (table must be available)
                    - Capacity check (guests ≤ table capacity)
                    - Operating hours validation
                    - No past reservations
                    """
    )
    @ApiResponses(value = {
            @ApiResponse(responseCode = "201", description = "Reservation created successfully"),
            @ApiResponse(responseCode = "400", description = "Validation error (invalid input, past time)"),
            @ApiResponse(responseCode = "404", description = "Customer or table not found"),
            @ApiResponse(responseCode = "409", description = "Business rule violation (double-booking, capacity exceeded, outside hours)")
    })
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public ReservationResponseDTO createReservation(@Valid @RequestBody ReservationRequestDTO request) {
        return reservationService.createReservation(request);
    }

    @Operation(summary = "Get reservation by ID", description = "Retrieve detailed information about a specific reservation")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Reservation found"),
            @ApiResponse(responseCode = "404", description = "Reservation not found")
    })
    @GetMapping("/{id}")
    public ReservationResponseDTO getReservation(
            @Parameter(description = "Reservation ID", required = true, example = "1")
            @PathVariable Long id) {
        return reservationService.getReservation(id);
    }

    @Operation(
            summary = "Cancel a reservation",
            description = "Cancel a reservation. Only PENDING or CONFIRMED reservations can be cancelled."
    )
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Reservation cancelled successfully"),
            @ApiResponse(responseCode = "404", description = "Reservation not found"),
            @ApiResponse(responseCode = "409", description = "Reservation cannot be cancelled (already CANCELLED or COMPLETED)")
    })
    @PatchMapping("/{id}/cancel")
    public ReservationResponseDTO cancelReservation(
            @Parameter(description = "Reservation ID", required = true, example = "1")
            @PathVariable Long id) {
        return reservationService.cancelReservation(id);
    }
}
