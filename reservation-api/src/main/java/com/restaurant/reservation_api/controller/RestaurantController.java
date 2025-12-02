package com.restaurant.reservation_api.controller;

import com.restaurant.reservation_api.dto.request.CreateRestaurantRequest;
import com.restaurant.reservation_api.dto.response.AvailabilityResponse;
import com.restaurant.reservation_api.dto.response.RestaurantResponse;
import com.restaurant.reservation_api.dto.response.TableResponse;
import com.restaurant.reservation_api.service.RestaurantService;
import com.restaurant.reservation_api.service.TableService;
import com.restaurant.reservation_api.service.AvailabilityService;
import jakarta.validation.Valid;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/api/restaurants")
public class RestaurantController {

    private final RestaurantService restaurantService;
    private final TableService tableService;
    private final AvailabilityService availabilityService;

    public RestaurantController(RestaurantService restaurantService,
                                TableService tableService,
                                AvailabilityService availabilityService) {
        this.restaurantService = restaurantService;
        this.tableService = tableService;
        this.availabilityService = availabilityService;
    }

    @GetMapping
    public ResponseEntity<List<RestaurantResponse>> getAllRestaurants() {
        List<RestaurantResponse> restaurants = restaurantService.getAllRestaurants();
        return ResponseEntity.ok(restaurants);
    }

    @GetMapping("/{id}")
    public ResponseEntity<RestaurantResponse> getRestaurantById(@PathVariable Long id) {
        RestaurantResponse restaurant = restaurantService.getRestaurantById(id);
        return ResponseEntity.ok(restaurant);
    }

    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<RestaurantResponse> createRestaurant(@Valid @RequestBody CreateRestaurantRequest request) {
        RestaurantResponse response = restaurantService.createRestaurant(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    /**
     * Gets available time slots for a restaurant on a specific date.
     * Filters out time slots that conflict with existing reservations.
     */
    @GetMapping("/{id}/availability")
    public ResponseEntity<AvailabilityResponse> getAvailability(
            @PathVariable Long id,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date) {
        restaurantService.validateRestaurantExists(id);
        var restaurant = restaurantService.getRestaurantEntity(id);
        var availableSlots = availabilityService.calculateAvailableTimeSlots(restaurant, date);
        AvailabilityResponse response = new AvailabilityResponse(id, date, availableSlots);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/{id}/tables")
    public ResponseEntity<List<TableResponse>> getTables(@PathVariable Long id) {
        restaurantService.validateRestaurantExists(id);
        List<TableResponse> tables = tableService.getTablesByRestaurantId(id);
        return ResponseEntity.ok(tables);
    }
}


