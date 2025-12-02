package com.restaurant.controller;

import com.restaurant.model.dto.request.CreateRestaurantRequest;
import com.restaurant.model.dto.response.RestaurantResponse;
import com.restaurant.model.dto.response.RestaurantSummaryResponse;
import com.restaurant.model.dto.response.SuccessResponse;
import com.restaurant.service.RestaurantService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Slf4j
@RestController
@RequestMapping("/api/restaurants")
@RequiredArgsConstructor
public class RestaurantController {

    private final RestaurantService restaurantService;

    /**
     * 获取所有餐厅
     * GET /api/restaurants
     */
    @GetMapping
    public ResponseEntity<SuccessResponse<List<RestaurantSummaryResponse>>> getAllRestaurants() {
        log.info("GET /api/restaurants - Fetching all restaurants");
        List<RestaurantSummaryResponse> restaurants = restaurantService.getAllRestaurants();
        return ResponseEntity.ok(SuccessResponse.of("Restaurants retrieved successfully", restaurants));
    }

    /**
     * 获取餐厅详情
     * GET /api/restaurants/{id}
     */
    @GetMapping("/{id}")
    public ResponseEntity<SuccessResponse<RestaurantResponse>> getRestaurantById(@PathVariable Long id) {
        log.info("GET /api/restaurants/{} - Fetching restaurant details", id);
        RestaurantResponse restaurant = restaurantService.getRestaurantById(id);
        return ResponseEntity.ok(SuccessResponse.of("Restaurant retrieved successfully", restaurant));
    }

    /**
     * 创建新餐厅
     * POST /api/restaurants
     */
    @PostMapping
    public ResponseEntity<SuccessResponse<RestaurantResponse>> createRestaurant(
            @Valid @RequestBody CreateRestaurantRequest request) {
        log.info("POST /api/restaurants - Creating new restaurant: {}", request.getName());
        RestaurantResponse restaurant = restaurantService.createRestaurant(request);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(SuccessResponse.of("Restaurant created successfully", restaurant));
    }

    /**
     * 搜索餐厅
     * GET /api/restaurants/search?name={name}
     */
    @GetMapping("/search")
    public ResponseEntity<SuccessResponse<List<RestaurantSummaryResponse>>> searchRestaurants(
            @RequestParam String name) {
        log.info("GET /api/restaurants/search?name={} - Searching restaurants", name);
        List<RestaurantSummaryResponse> restaurants = restaurantService.searchRestaurants(name);
        return ResponseEntity.ok(SuccessResponse.of("Restaurants found", restaurants));
    }

    /**
     * 获取餐厅的餐桌
     * GET /api/restaurants/{id}/tables
     */
    @GetMapping("/{id}/tables")
    public ResponseEntity<SuccessResponse<Object>> getRestaurantTables(@PathVariable Long id) {
        log.info("GET /api/restaurants/{}/tables - Fetching restaurant tables", id);
        // 注意：这个方法需要在 TableService 中添加，暂时返回占位符
        return ResponseEntity.ok(SuccessResponse.of("This endpoint will return restaurant tables", null));
    }
}
