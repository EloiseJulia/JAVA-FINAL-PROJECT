package com.restaurant.reservation.controller;

import com.restaurant.reservation.dto.RestaurantRequest;
import com.restaurant.reservation.dto.RestaurantResponse;
import com.restaurant.reservation.service.RestaurantService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/restaurants") // RESTful URL 结构
public class RestaurantController {

    private final RestaurantService restaurantService;

    // 构造器注入
    public RestaurantController(RestaurantService restaurantService) {
        this.restaurantService = restaurantService;
    }

    // 1. 创建餐厅 (POST)
    @PostMapping
    public ResponseEntity<RestaurantResponse> createRestaurant(@Valid @RequestBody RestaurantRequest request) {
        // @Valid 触发 DTO 上的验证，错误会被 GlobalExceptionHandler 捕获
        RestaurantResponse response = restaurantService.createRestaurant(request);
        return new ResponseEntity<>(response, HttpStatus.CREATED); // 201 Created
    }

    // 2. 获取所有餐厅 (GET)
    @GetMapping
    public ResponseEntity<List<RestaurantResponse>> getAllRestaurants() {
        List<RestaurantResponse> restaurants = restaurantService.getAllRestaurants();
        return ResponseEntity.ok(restaurants); // 200 OK
    }

    // 3. 获取单个餐厅 (GET)
    @GetMapping("/{id}")
    public ResponseEntity<RestaurantResponse> getRestaurantById(@PathVariable Long id) {
        RestaurantResponse response = restaurantService.getRestaurantById(id);
        return ResponseEntity.ok(response); // 200 OK
    }
}