package com.restaurant.controller;

import com.restaurant.dto.common.ApiResponse;
import com.restaurant.dto.response.AvailabilityResponse;
import com.restaurant.dto.response.RestaurantDetailsResponse;
import com.restaurant.dto.response.RestaurantResponse;
import com.restaurant.service.AvailabilityService;
import com.restaurant.service.RestaurantService;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/api/restaurants")
public class RestaurantController {

    private final RestaurantService restaurantService;
    private final AvailabilityService availabilityService;

    public RestaurantController(RestaurantService restaurantService, AvailabilityService availabilityService) {
        this.restaurantService = restaurantService;
        this.availabilityService = availabilityService;
    }

    @GetMapping
    public ApiResponse<List<RestaurantResponse>> getAllRestaurants() {
        return ApiResponse.success(restaurantService.getAllRestaurants());
    }

    @GetMapping("/{id}")
    public ApiResponse<RestaurantDetailsResponse> getRestaurantById(@PathVariable Long id) {
        return ApiResponse.success(restaurantService.getRestaurantById(id));
    }

    @GetMapping("/{id}/availability")
    public ApiResponse<AvailabilityResponse> checkAvailability(
            @PathVariable Long id,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date,
            @RequestParam(defaultValue = "2") int partySize) {

        return ApiResponse.success(
                availabilityService.checkAvailability(id, date, partySize));
    }
}