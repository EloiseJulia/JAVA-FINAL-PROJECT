package com.restaurant.reservation_api.controller;

import com.restaurant.reservation_api.dto.AvailabilityResponse;
import com.restaurant.reservation_api.dto.RestaurantDTO;
import com.restaurant.reservation_api.service.RestaurantService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/api/restaurants")
@Tag(name = "Restaurants", description = "餐厅管理API")
public class RestaurantController {
    
    private final RestaurantService restaurantService;
    
    public RestaurantController(RestaurantService restaurantService) {
        this.restaurantService = restaurantService;
    }
    
    @GetMapping
    @Operation(summary = "获取所有餐厅", description = "返回所有餐厅的列表")
    public ResponseEntity<List<RestaurantDTO>> getAllRestaurants() {
        List<RestaurantDTO> restaurants = restaurantService.getAllRestaurants();
        return ResponseEntity.ok(restaurants);
    }
    
    @GetMapping("/{id}")
    @Operation(summary = "获取餐厅详情", description = "根据ID获取餐厅详细信息，包括所有桌子")
    public ResponseEntity<RestaurantDTO> getRestaurantById(@PathVariable Long id) {
        RestaurantDTO restaurant = restaurantService.getRestaurantById(id);
        return ResponseEntity.ok(restaurant);
    }
    
    @GetMapping("/{id}/availability")
    @Operation(summary = "检查餐厅可用性", description = "检查指定日期餐厅的可用时间槽")
    public ResponseEntity<AvailabilityResponse> checkAvailability(
            @PathVariable Long id,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date) {
        AvailabilityResponse availability = restaurantService.checkAvailability(id, date);
        return ResponseEntity.ok(availability);
    }
}

