package com.restaurant.reservation_api.controller;

import com.restaurant.reservation_api.dto.request.CreateRestaurantRequest;
import com.restaurant.reservation_api.dto.response.RestaurantResponse;
import com.restaurant.reservation_api.service.RestaurantService;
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


@RestController
@RequestMapping("/api/restaurants")
@Tag(name = "Restaurant Management", description = "APIs for managing restaurants and checking availability")
public class RestaurantController {
    
    private final RestaurantService restaurantService;
    public RestaurantController(RestaurantService restaurantService) {
        this.restaurantService = restaurantService;
    }
    

    @PostMapping
    @Operation(summary = "Create a new restaurant", description = "Register a new restaurant in the system")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "201", description = "Restaurant created successfully"),
        @ApiResponse(responseCode = "400", description = "Invalid input data or invalid opening hours")
    })
    public ResponseEntity<RestaurantResponse> createRestaurant(
            @Valid @RequestBody CreateRestaurantRequest request) {
        
        RestaurantResponse response = restaurantService.createRestaurant(request);
        
        return ResponseEntity
            .status(HttpStatus.CREATED)
            .header("Location", "/api/restaurants/" + response.getId())
            .body(response);
    }
    

    @GetMapping("/{id}")
    @Operation(summary = "Get restaurant by ID", description = "Retrieve restaurant details by its unique ID")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Restaurant found"),
        @ApiResponse(responseCode = "404", description = "Restaurant not found")
    })
    public ResponseEntity<RestaurantResponse> getRestaurant(
            @Parameter(description = "Restaurant ID", required = true, example = "1")
            @PathVariable Long id) {
        
        RestaurantResponse response = restaurantService.getRestaurantById(id);
        return ResponseEntity.ok(response);
    }
    

    @GetMapping
    @Operation(summary = "Get all restaurants", description = "Retrieve a list of all restaurants")
    @ApiResponse(responseCode = "200", description = "Successfully retrieved restaurant list")
    public ResponseEntity<List<RestaurantResponse>> getAllRestaurants() {
        
        List<RestaurantResponse> responses = restaurantService.getAllRestaurants();
        return ResponseEntity.ok(responses);
    }
    

    @GetMapping("/{id}/availability")
    @Operation(summary = "Check restaurant availability", 
               description = "Check if a restaurant has available tables for a specific date")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Availability check completed"),
        @ApiResponse(responseCode = "404", description = "Restaurant not found")
    })
    public ResponseEntity<Boolean> checkAvailability(
            @Parameter(description = "Restaurant ID", required = true, example = "1")
            @PathVariable Long id,
            
            @Parameter(description = "Date to check availability", required = true, example = "2024-12-15")
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date) {
        
        boolean isAvailable = restaurantService.checkAvailability(id, date);
        return ResponseEntity.ok(isAvailable);
    }
}