package com.restaurant.reservation_api.controller;

import com.restaurant.reservation_api.dto.request.CreateRestaurantRequest;
import com.restaurant.reservation_api.dto.response.RestaurantResponse;
import com.restaurant.reservation_api.dto.response.TableResponse;
import com.restaurant.reservation_api.model.Restaurant;
import com.restaurant.reservation_api.service.RestaurantService;
import jakarta.validation.Valid;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.List;

@RestController
@RequestMapping("/api/restaurants")
public class RestaurantController {

    private final RestaurantService restaurantService;

    public RestaurantController(RestaurantService restaurantService) {
        this.restaurantService = restaurantService;
    }

    @GetMapping
    public List<RestaurantResponse> getAllRestaurants() {
        return restaurantService.getAllRestaurants().stream()
                .map(RestaurantResponse::fromEntity)
                .toList();
    }

    @GetMapping("/{id}")
    public RestaurantResponse getRestaurant(@PathVariable("id") Long id) {
        var restaurant = restaurantService.getRestaurantById(id);
        return RestaurantResponse.fromEntity(restaurant);
    }

    @GetMapping("/{id}/availability")
    public List<TableResponse> getAvailableTables(
            @PathVariable("id") Long id,
            @RequestParam("timeSlot") @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime timeSlot) {
        return restaurantService.getAvailableTables(id, timeSlot).stream()
                .map(TableResponse::fromEntity)
                .toList();
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public RestaurantResponse createRestaurant(@Valid @RequestBody CreateRestaurantRequest request) {
        Restaurant restaurant = restaurantService.createRestaurant(request);
        return RestaurantResponse.fromEntity(restaurant);
    }
}