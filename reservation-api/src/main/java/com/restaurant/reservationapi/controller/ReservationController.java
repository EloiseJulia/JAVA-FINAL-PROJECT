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
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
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
    private final com.restaurant.reservationapi.service.CustomerService customerService;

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
    @PreAuthorize("hasRole('CUSTOMER')")
    public ReservationResponseDTO createReservation(
            @Valid @RequestBody ReservationRequestDTO request,
            @AuthenticationPrincipal UserDetails userDetails) {
        Long currentCustomerId = customerService.getCustomerIdByEmail(userDetails.getUsername());
        ReservationRequestDTO adjusted = new ReservationRequestDTO(
                currentCustomerId,
                request.tableId(),
                request.reservationTime(),
                request.numGuests());
        return reservationService.createReservation(adjusted);
    }

    @Operation(summary = "Get reservation by ID", description = "Retrieve detailed information about a specific reservation")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Reservation found"),
            @ApiResponse(responseCode = "404", description = "Reservation not found")
    })
    @GetMapping("/{id}")
    @PreAuthorize("hasRole('CUSTOMER')")
    public ReservationResponseDTO getReservation(
            @Parameter(description = "Reservation ID", required = true, example = "1")
            @PathVariable Long id,
            @AuthenticationPrincipal UserDetails userDetails) {
        return reservationService.getReservationForCustomer(id, userDetails.getUsername());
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
    @PreAuthorize("hasRole('CUSTOMER')")
    public ReservationResponseDTO cancelReservation(
            @Parameter(description = "Reservation ID", required = true, example = "1")
            @PathVariable Long id,
            @AuthenticationPrincipal UserDetails userDetails) {
        return reservationService.cancelReservationForCustomer(id, userDetails.getUsername());
    }

    @Operation(
            summary = "Confirm a reservation",
            description = "Confirm a reservation created by a customer. Only PENDING reservations can be confirmed.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Reservation confirmed successfully"),
            @ApiResponse(responseCode = "404", description = "Reservation not found"),
            @ApiResponse(responseCode = "409", description = "Reservation is not in a confirmable state")
    })
    @PatchMapping("/{id}/confirm")
    @PreAuthorize("hasRole('CUSTOMER')")
    public ReservationResponseDTO confirmReservation(
            @Parameter(description = "Reservation ID", required = true, example = "1")
            @PathVariable Long id,
            @AuthenticationPrincipal UserDetails userDetails) {
        return reservationService.confirmReservationForCustomer(id, userDetails.getUsername());
    }

    @Operation(
            summary = "Mark reservation as completed (check-in)",
            description = "Mark a reservation as completed after guests arrive. Only CONFIRMED reservations can be completed.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Reservation marked as completed"),
            @ApiResponse(responseCode = "404", description = "Reservation not found"),
            @ApiResponse(responseCode = "409", description = "Reservation is not in a completable state")
    })
    @PatchMapping("/{id}/complete")
    @PreAuthorize("hasRole('CUSTOMER')")
    public ReservationResponseDTO completeReservation(
            @Parameter(description = "Reservation ID", required = true, example = "1")
            @PathVariable Long id,
            @AuthenticationPrincipal UserDetails userDetails) {
        return reservationService.completeReservationForCustomer(id, userDetails.getUsername());
    }

    @Operation(
            summary = "Mark reservation as no-show",
            description = "Mark a confirmed reservation as NO_SHOW when guests did not arrive.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Reservation marked as no-show"),
            @ApiResponse(responseCode = "404", description = "Reservation not found"),
            @ApiResponse(responseCode = "409", description = "Reservation is not in a no-show state")
    })
    @PatchMapping("/{id}/no-show")
    @PreAuthorize("hasRole('CUSTOMER')")
    public ReservationResponseDTO markNoShow(
            @Parameter(description = "Reservation ID", required = true, example = "1")
            @PathVariable Long id,
            @AuthenticationPrincipal UserDetails userDetails) {
        return reservationService.markNoShowForCustomer(id, userDetails.getUsername());
    }
}
