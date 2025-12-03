package com.restaurant.reservation_api.controller;

import com.restaurant.reservation_api.dto.response.RestaurantResponse;
import com.restaurant.reservation_api.entity.Restaurant;
import com.restaurant.reservation_api.service.RestaurantService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/restaurants") // 定义基础 URL
public class RestaurantController {

    private final RestaurantService restaurantService;

    // 构造函数注入 Service
    public RestaurantController(RestaurantService restaurantService) {
        this.restaurantService = restaurantService;
    }

    // 1. 获取所有餐厅列表
    // GET http://localhost:8080/api/restaurants
    @GetMapping
    public ResponseEntity<List<RestaurantResponse>> getAllRestaurants() {
        List<Restaurant> restaurants = restaurantService.getAllRestaurants();
        
        // 把 Entity 列表转换成 DTO 列表 (Clean Code 要求不暴露 Entity)
        List<RestaurantResponse> response = restaurants.stream()
                .map(RestaurantResponse::new)
                .collect(Collectors.toList());
        
        return ResponseEntity.ok(response);
    }

    // 2. 获取单个餐厅详情
    // GET http://localhost:8080/api/restaurants/1
    @GetMapping("/{id}")
    public ResponseEntity<RestaurantResponse> getRestaurantById(@PathVariable Long id) {
        Restaurant restaurant = restaurantService.getRestaurantById(id);
        return ResponseEntity.ok(new RestaurantResponse(restaurant));
    }

    @GetMapping("/{id}/availability")
    public ResponseEntity<Map<String, Object>> checkAvailability(
            @PathVariable Long id,
            @RequestParam LocalDateTime dateTime) { // Spring Boot 3 通常能自动转换 ISO 格式时间
        
        Map<String, Object> availability = restaurantService.checkAvailability(id, dateTime);
        return ResponseEntity.ok(availability);
    }
}