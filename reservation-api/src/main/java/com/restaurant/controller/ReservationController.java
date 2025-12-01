package com.restaurant.controller;

import com.restaurant.dto.request.CreateReservationRequest;
import com.restaurant.dto.response.ReservationResponse;
import com.restaurant.dto.response.ReservationResponseMapper;
import com.restaurant.entity.Reservation;
import com.restaurant.exception.AuthorizationException;
import com.restaurant.service.ReservationService;
import com.restaurant.security.UserAccountDetails;
import jakarta.validation.Valid;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/reservations")
public class ReservationController {

    private final ReservationService reservationService;

    public ReservationController(ReservationService reservationService) {
        this.reservationService = reservationService;
    }

    @PostMapping
    public ReservationResponse create(
            @Valid @RequestBody CreateReservationRequest request
    ) {
        ensureCustomerAccess(request.customerId());
        return ReservationResponseMapper.toResponse(
                reservationService.createReservation(
                        request.restaurantId(),
                        request.tableId(),
                        request.customerId(),
                        request.reservationDate(),
                        request.startTime(),
                        request.guestCount()
                )
        );
    }

    @GetMapping("/{id}")
    public ReservationResponse getById(@PathVariable Long id) {
        Reservation reservation = reservationService.getById(id);
        ensureCustomerAccess(reservation.getCustomer().getId());
        return ReservationResponseMapper.toResponse(reservation);
    }

    @PostMapping("/{id}/cancel")
    public ReservationResponse cancel(@PathVariable Long id) {
        Reservation reservation = reservationService.getById(id);
        ensureCustomerAccess(reservation.getCustomer().getId());
        return ReservationResponseMapper.toResponse(reservationService.cancel(id));
    }

    @PreAuthorize("hasRole('ADMIN')")
    @PostMapping("/{id}/confirm")
    public ReservationResponse confirm(@PathVariable Long id) {
        return ReservationResponseMapper.toResponse(reservationService.confirm(id));
    }

    @PreAuthorize("hasRole('ADMIN')")
    @PostMapping("/{id}/complete")
    public ReservationResponse complete(@PathVariable Long id) {
        return ReservationResponseMapper.toResponse(reservationService.complete(id));
    }

    private void ensureCustomerAccess(Long customerId) {
        UserAccountDetails user = currentUser();
        if (!user.isAdmin() && !customerId.equals(user.getCustomerId())) {
            throw new AuthorizationException("Operation not allowed for this customer");
        }
    }

    private UserAccountDetails currentUser() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication == null || !(authentication.getPrincipal() instanceof UserAccountDetails user)) {
            throw new AuthorizationException("Authentication required");
        }
        return user;
    }
}



