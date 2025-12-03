package com.restaurant.reservation_api.controller;

import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.restaurant.reservation_api.dto.DiningTableResponse;
import com.restaurant.reservation_api.dto.RestaurantDetailResponse;
import com.restaurant.reservation_api.dto.RestaurantResponse;
import com.restaurant.reservation_api.service.RestaurantService;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestParam;

@RestController
@RequestMapping("/api/restaurants")
public class RestaurantController {
    private final RestaurantService restaurantService;

    public RestaurantController(RestaurantService restaurantService) {
        this.restaurantService = restaurantService;
    }

    @GetMapping
    public ResponseEntity<List<RestaurantResponse>> getAllRestaurants() {
        List<RestaurantResponse> restaurants = restaurantService.getAllRestaurants();
        return ResponseEntity.ok(restaurants);
    }

    @GetMapping("/{id}")
    public ResponseEntity<RestaurantDetailResponse> getMovieById(@PathVariable Long id) {
        RestaurantDetailResponse restaurantDetailResponse = restaurantService.getDetail(id);
        return ResponseEntity.ok(restaurantDetailResponse);
    }

    @GetMapping("/{restaurantId}/availability")
    public ResponseEntity<List<DiningTableResponse>> checkAvailability(
            @PathVariable Long restaurantId,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.TIME) LocalTime time) {

        return ResponseEntity.ok(restaurantService.checkAvailability(restaurantId, date, time));
    }

}
