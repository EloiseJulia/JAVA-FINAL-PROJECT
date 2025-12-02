package com.restaurant.controller;

import com.restaurant.dto.response.AvailabilityResponse;
import com.restaurant.dto.response.RestaurantResponse;
import com.restaurant.dto.response.RestaurantSummaryResponse;
import com.restaurant.service.RestaurantService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/api/restaurants")
@Tag(name = "Restaurants", description = "Restaurant management and availability APIs")
public class RestaurantController {
    
    private final RestaurantService restaurantService;
    
    public RestaurantController(RestaurantService restaurantService) {
        this.restaurantService = restaurantService;
    }
    
    @GetMapping
    @Operation(
        summary = "Get all restaurants",
        description = "Retrieve a list of all available restaurants with basic information"
    )
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Successfully retrieved restaurants")
    })
    public ResponseEntity<List<RestaurantSummaryResponse>> getAllRestaurants() {
        List<RestaurantSummaryResponse> restaurants = restaurantService.getAllRestaurants();
        return ResponseEntity.ok(restaurants);
    }
    
    @GetMapping("/{id}")
    @Operation(
        summary = "Get restaurant by ID",
        description = "Retrieve detailed information about a specific restaurant including all tables"
    )
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Restaurant found"),
        @ApiResponse(responseCode = "404", description = "Restaurant not found", content = @Content)
    })
    public ResponseEntity<RestaurantResponse> getRestaurantById(
        @Parameter(description = "Restaurant ID", example = "1", required = true)
        @PathVariable Long id
    ) {
        RestaurantResponse response = restaurantService.getRestaurantById(id);
        return ResponseEntity.ok(response);
    }
    
    @GetMapping("/{id}/availability")
    @Operation(
        summary = "Check restaurant availability",
        description = "Check available time slots for a specific restaurant on a given date"
    )
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Availability information retrieved"),
        @ApiResponse(responseCode = "404", description = "Restaurant not found", content = @Content)
    })
    public ResponseEntity<AvailabilityResponse> checkAvailability(
        @Parameter(description = "Restaurant ID", example = "1", required = true)
        @PathVariable Long id,
        @Parameter(description = "Date to check availability (YYYY-MM-DD)", example = "2025-12-15", required = true)
        @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date
    ) {
        AvailabilityResponse response = restaurantService.checkAvailability(id, date);
        return ResponseEntity.ok(response);
    }
}

