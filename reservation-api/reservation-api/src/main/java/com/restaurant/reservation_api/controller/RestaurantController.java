package com.restaurant.reservation_api.controller;

import com.restaurant.reservation_api.dto.request.CreateDiningTableRequest;
import com.restaurant.reservation_api.dto.request.CreateRestaurantRequest;
import com.restaurant.reservation_api.dto.request.UpdateRestaurantRequest;
import com.restaurant.reservation_api.dto.response.DiningTableResponse;
import com.restaurant.reservation_api.dto.response.RestaurantResponse;
import com.restaurant.reservation_api.dto.response.RestaurantSummaryResponse;
import com.restaurant.reservation_api.dto.response.TableAvailabilityResponse;
import com.restaurant.reservation_api.service.RestaurantService;
import jakarta.validation.Valid;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/api/restaurants")
public class RestaurantController {

    private final RestaurantService restaurantService;

    public RestaurantController(RestaurantService restaurantService) {
        this.restaurantService = restaurantService;
    }

    @GetMapping
    public List<RestaurantSummaryResponse> listRestaurants() {
        return restaurantService.getAllRestaurants();
    }

    @GetMapping("/{restaurantId}")
    public RestaurantResponse getRestaurant(@PathVariable Long restaurantId) {
        return restaurantService.getRestaurant(restaurantId);
    }

    @PostMapping
    public ResponseEntity<RestaurantResponse> createRestaurant(@Valid @RequestBody CreateRestaurantRequest request) {
        RestaurantResponse response = restaurantService.createRestaurant(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @PutMapping("/{restaurantId}")
    public RestaurantResponse updateRestaurant(@PathVariable Long restaurantId,
            @Valid @RequestBody UpdateRestaurantRequest request) {
        return restaurantService.updateRestaurant(restaurantId, request);
    }

    @PostMapping("/{restaurantId}/tables")
    public ResponseEntity<DiningTableResponse> addTable(@PathVariable Long restaurantId,
            @Valid @RequestBody CreateDiningTableRequest request) {
        DiningTableResponse response = restaurantService.addTable(restaurantId, request);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @DeleteMapping("/{restaurantId}/tables/{tableId}")
    public ResponseEntity<Void> removeTable(@PathVariable Long restaurantId, @PathVariable Long tableId) {
        restaurantService.removeTable(restaurantId, tableId);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/{restaurantId}/availability")
    public List<TableAvailabilityResponse> getAvailability(@PathVariable Long restaurantId,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date,
            @RequestParam(required = false) Integer partySize) {
        return restaurantService.getAvailability(restaurantId, date, partySize);
    }

    @GetMapping("/{restaurantId}/tables/{tableId}/availability")
    public TableAvailabilityResponse getTableAvailability(@PathVariable Long restaurantId,
            @PathVariable Long tableId,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date) {
        return restaurantService.getTableAvailability(restaurantId, tableId, date);
    }
}
