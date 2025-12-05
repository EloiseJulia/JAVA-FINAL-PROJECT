package com.restaurant.reservation_api.controller;

import com.restaurant.reservation_api.dto.request.CheckAvailabilityRequest;
import com.restaurant.reservation_api.dto.request.CreateRestaurantRequest;
import com.restaurant.reservation_api.dto.request.CreateTableRequest;
import com.restaurant.reservation_api.dto.request.TableSuggestionRequest;
import com.restaurant.reservation_api.dto.request.TimeSlotRequest;
import com.restaurant.reservation_api.dto.response.AvailabilityResponse;
import com.restaurant.reservation_api.dto.response.RestaurantResponse;
import com.restaurant.reservation_api.dto.response.RestaurantWithReviewsResponse;
import com.restaurant.reservation_api.dto.response.TableResponse;
import com.restaurant.reservation_api.dto.response.TableSuggestionResponse;
import com.restaurant.reservation_api.dto.response.TimeSlotResponse;
import com.restaurant.reservation_api.service.AvailabilityService;
import com.restaurant.reservation_api.service.RestaurantService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/restaurants")
@RequiredArgsConstructor
@Tag(name = "Restaurants", description = "Restaurant management endpoints")
public class RestaurantController {

    private final RestaurantService restaurantService;
    private final AvailabilityService availabilityService;

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Create a new restaurant", security = @SecurityRequirement(name = "Bearer Authentication"))
    public ResponseEntity<RestaurantResponse> createRestaurant(
            @Valid @RequestBody CreateRestaurantRequest request) {
        RestaurantResponse response = restaurantService.createRestaurant(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @GetMapping
    @Operation(summary = "Get all restaurants")
    public ResponseEntity<List<RestaurantResponse>> getAllRestaurants() {
        List<RestaurantResponse> restaurants = restaurantService.getAllRestaurants();
        return ResponseEntity.ok(restaurants);
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get restaurant by ID")
    public ResponseEntity<RestaurantResponse> getRestaurant(@PathVariable Long id) {
        RestaurantResponse restaurant = restaurantService.getRestaurantById(id);
        return ResponseEntity.ok(restaurant);
    }

    @GetMapping("/{id}/with-reviews")
    @Operation(summary = "Get restaurant with reviews")
    public ResponseEntity<RestaurantWithReviewsResponse> getRestaurantWithReviews(@PathVariable Long id) {
        RestaurantWithReviewsResponse restaurant = restaurantService.getRestaurantWithReviews(id);
        return ResponseEntity.ok(restaurant);
    }

    @PostMapping("/{restaurantId}/tables")
    @ResponseStatus(HttpStatus.CREATED)
    @PreAuthorize("hasRole('ADMIN') or hasRole('RESTAURANT_OWNER')")
    @Operation(summary = "Add table to restaurant", security = @SecurityRequirement(name = "Bearer Authentication"))
    public ResponseEntity<TableResponse> addTable(
            @PathVariable Long restaurantId,
            @Valid @RequestBody CreateTableRequest request) {
        TableResponse response = restaurantService.addTableToRestaurant(restaurantId, request);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @GetMapping("/{restaurantId}/tables")
    @Operation(summary = "Get restaurant tables")
    public ResponseEntity<List<TableResponse>> getRestaurantTables(
            @PathVariable Long restaurantId) {
        List<TableResponse> tables = restaurantService.getRestaurantTables(restaurantId);
        return ResponseEntity.ok(tables);
    }

    @DeleteMapping("/tables/{tableId}")
    @PreAuthorize("hasRole('ADMIN') or hasRole('RESTAURANT_OWNER')")
    @Operation(summary = "Delete table", security = @SecurityRequirement(name = "Bearer Authentication"))
    public ResponseEntity<Void> deleteTable(@PathVariable Long tableId) {
        restaurantService.deleteTable(tableId);
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/{restaurantId}/availability")
    @Operation(summary = "Check table availability")
    public ResponseEntity<AvailabilityResponse> checkAvailability(
            @PathVariable Long restaurantId,
            @Valid @RequestBody CheckAvailabilityRequest request) {
        AvailabilityResponse response = availabilityService.checkAvailability(restaurantId, request);
        return ResponseEntity.ok(response);
    }

    @PostMapping("/{restaurantId}/suggestions/times")
    @Operation(summary = "Get smart time suggestions")
    public ResponseEntity<List<TimeSlotResponse>> getTimeSuggestions(
            @PathVariable Long restaurantId,
            @Valid @RequestBody TimeSlotRequest request) {
        List<TimeSlotResponse> suggestions = availabilityService
                .getSmartTimeSuggestions(restaurantId, request);
        return ResponseEntity.ok(suggestions);
    }

    @PostMapping("/{restaurantId}/suggestions/tables")
    @Operation(summary = "Get table suggestions")
    public ResponseEntity<List<TableSuggestionResponse>> getTableSuggestions(
            @PathVariable Long restaurantId,
            @Valid @RequestBody TableSuggestionRequest request) {
        List<TableSuggestionResponse> suggestions = availabilityService
                .getTableSuggestions(restaurantId, request);
        return ResponseEntity.ok(suggestions);
    }
}