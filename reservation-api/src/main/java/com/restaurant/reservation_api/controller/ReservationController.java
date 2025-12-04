package com.restaurant.reservation_api.controller;

import com.restaurant.reservation_api.dto.ReservationDTO;
import com.restaurant.reservation_api.dto.ReservationRequestDTO;
import com.restaurant.reservation_api.entity.User;
import com.restaurant.reservation_api.security.JwtUtil;
import com.restaurant.reservation_api.service.ReservationService;
import com.restaurant.reservation_api.service.UserService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/reservations")
@RequiredArgsConstructor
public class ReservationController {

    private final ReservationService reservationService;
    private final JwtUtil jwtUtil;
    private final UserService userService;

    @PatchMapping("/{id}/confirm")
    public ReservationDTO confirm(@PathVariable Long id) {
        return reservationService.confirmReservation(id);
    }

    @PatchMapping("/{id}/complete")
    public ReservationDTO complete(@PathVariable Long id) {
        return reservationService.completeReservation(id);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public ReservationDTO create(@Valid @RequestBody ReservationRequestDTO request,
                                 @RequestHeader("Authorization") String authHeader) {
        System.out.println(">>> Current authorities: " +
                SecurityContextHolder.getContext().getAuthentication());
        System.out.println(">>> Current authorities: " +
                SecurityContextHolder.getContext().getAuthentication().getAuthorities());

        String token = authHeader.substring(7);
        String username = jwtUtil.extractUsername(token);
        User user = userService.findByUsername(username)
                               .orElseThrow(() -> new IllegalArgumentException("User does not exist"));
        return reservationService.createReservation(request, user);
    }

    @GetMapping("/my")
    public List<ReservationDTO> getMyReservations(@RequestHeader("Authorization") String authHeader) {
        String token = authHeader.substring(7);
        String username = jwtUtil.extractUsername(token);
        return reservationService.getCustomerReservationsByUsername(username);
    }

    @GetMapping("/{id}")
    public ReservationDTO getById(@PathVariable Long id) {
        return reservationService.getReservationById(id);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void cancel(@PathVariable Long id) {
        reservationService.cancelReservation(id);
    }
}