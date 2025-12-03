// src/main/java/com/restaurant/reservation_api/controller/CustomerController.java
package com.restaurant.reservation_api.controller;

import com.restaurant.reservation_api.dto.CustomerDTO;
import com.restaurant.reservation_api.dto.CustomerRequestDTO;
import com.restaurant.reservation_api.dto.ReservationDTO;
import com.restaurant.reservation_api.service.CustomerService;
import com.restaurant.reservation_api.service.ReservationService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * Controller for customer endpoints.
 */
@RestController
@RequestMapping("/customers")
@RequiredArgsConstructor
public class CustomerController {
    private final CustomerService customerService;
    private final ReservationService reservationService;

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public CustomerDTO create(@Valid @RequestBody CustomerRequestDTO request) {
        return customerService.createCustomer(request);
    }

    @GetMapping("/{id}")
    public CustomerDTO getById(@PathVariable Long id) {
        return customerService.getCustomerById(id);
    }

    @GetMapping("/{id}/reservations")
    public List<ReservationDTO> getReservations(@PathVariable Long id) {
        return reservationService.getCustomerReservations(id);
    }
}