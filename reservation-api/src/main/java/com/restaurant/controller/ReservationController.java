package com.restaurant.controller;

import com.restaurant.dto.request.CreateReservationRequest;
import com.restaurant.dto.response.ReservationResponse;
import com.restaurant.mapper.SimpleMapper;
import com.restaurant.model.Reservation;
import com.restaurant.service.ReservationService;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/reservations")
public class ReservationController {
    private final ReservationService service;
    public ReservationController(ReservationService service) { this.service = service; }

    @PostMapping
    public ResponseEntity<ReservationResponse> create(@Validated @RequestBody CreateReservationRequest req) {
        Reservation r = service.create(req);
        return ResponseEntity.status(201).body(SimpleMapper.toReservationResponse(r));
    }

    @GetMapping("/{id}")
    public ReservationResponse get(@PathVariable Long id) {
        return SimpleMapper.toReservationResponse(service.findById(id));
    }

    @PostMapping("/{id}/cancel")
    public ResponseEntity<?> cancel(@PathVariable Long id) {
        service.cancel(id);
        return ResponseEntity.ok().body(Map.of("message","cancelled"));
    }

    @GetMapping("/customer/{customerId}")
    public List<ReservationResponse> customerHistory(@PathVariable Long customerId) {
        return service.findByCustomer(customerId).stream().map(SimpleMapper::toReservationResponse).collect(Collectors.toList());
    }

    @GetMapping("/availability")
    public List<ReservationResponse> checkAvailability(@RequestParam Long restaurantId, @RequestParam String date) {
        var d = LocalDate.parse(date);
        return service.findRestaurantAvailability(restaurantId, d).stream().map(SimpleMapper::toReservationResponse).collect(Collectors.toList());
    }
}

