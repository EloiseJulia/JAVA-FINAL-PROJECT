// controller/AvailabilityController.java
package com.restaurant.reservationapi.controller;

import com.restaurant.reservationapi.dto.request.AvailabilityRequest;
import com.restaurant.reservationapi.dto.response.AvailabilityResponse;
import com.restaurant.reservationapi.service.AvailabilityService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/availability")
public class AvailabilityController {

    private final AvailabilityService availabilityService;

    @Autowired
    public AvailabilityController(AvailabilityService availabilityService) {
        this.availabilityService = availabilityService;
    }

    @PostMapping
    public ResponseEntity<AvailabilityResponse> checkAvailability(@Valid @RequestBody AvailabilityRequest request) {
        AvailabilityResponse response = availabilityService.checkAvailability(request);
        return ResponseEntity.ok(response);
    }
}