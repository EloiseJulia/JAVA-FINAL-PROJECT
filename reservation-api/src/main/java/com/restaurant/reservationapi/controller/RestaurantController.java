package com.restaurant.reservationapi.controller;

import com.restaurant.reservationapi.dto.request.CreateRestaurantRequest;
import com.restaurant.reservationapi.dto.response.AvailabilityResponse;
import com.restaurant.reservationapi.dto.response.RestaurantResponse;
import com.restaurant.reservationapi.service.RestaurantService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;

@Tag(name = "Restaurant Management", description = "APIs for managing restaurants and checking availability")
@RestController
@RequestMapping("/api/restaurants")
public class RestaurantController {
    private final RestaurantService restaurantService;

    public RestaurantController(RestaurantService restaurantService) {
        this.restaurantService = restaurantService;
    }

    @Operation(summary = "Create a new restaurant", description = "Creates a new restaurant with tables")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "201", description = "Restaurant created successfully"),
            @ApiResponse(responseCode = "400", description = "Invalid input data")
    })
    @PostMapping
    public ResponseEntity<RestaurantResponse> create(@Valid @RequestBody CreateRestaurantRequest req) {
        RestaurantResponse resp = restaurantService.create(req);
        return new ResponseEntity<>(resp, HttpStatus.CREATED);
    }

    @Operation(summary = "Get all restaurants", description = "Retrieves a list of all restaurants")
    @ApiResponse(responseCode = "200", description = "Successfully retrieved restaurant list")
    @GetMapping
    public List<RestaurantResponse> all() {
        return restaurantService.getAll();
    }

    @Operation(summary = "Get restaurant by ID", description = "Retrieves detailed information about a specific restaurant")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Restaurant found"),
            @ApiResponse(responseCode = "404", description = "Restaurant not found")
    })
    @GetMapping("/{id}")
    public RestaurantResponse one(@Parameter(description = "Restaurant ID") @PathVariable("id") Long id) {
        return restaurantService.getById(id);
    }

    @Operation(summary = "Check restaurant availability", description = "Checks table availability for a specific date")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Availability information retrieved"),
            @ApiResponse(responseCode = "404", description = "Restaurant not found")
    })
    @GetMapping("/{id}/availability")
    public AvailabilityResponse checkAvailability(
            @Parameter(description = "Restaurant ID") @PathVariable("id") Long id,
            @Parameter(description = "Date to check (format: YYYY-MM-DD)") @RequestParam(name = "date") @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date) {
        return restaurantService.checkAvailability(id, date);
    }
}
