package com.restaurant.reservation.controller;

import com.restaurant.reservation.dto.RestaurantRequest;
import com.restaurant.reservation.dto.RestaurantResponse;
import com.restaurant.reservation.dto.TableRequest; // 新增导入
import com.restaurant.reservation.dto.TableResponse; // 新增导入
import com.restaurant.reservation.dto.AvailabilityResponse;
import com.restaurant.reservation.service.RestaurantService;
import com.restaurant.reservation.service.ReservationService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/api/restaurants")
public class RestaurantController {

    private final RestaurantService restaurantService;
    private final ReservationService reservationService;

    // 构造器注入
    public RestaurantController(RestaurantService restaurantService, ReservationService reservationService) {
        this.restaurantService = restaurantService;
        this.reservationService = reservationService;
    }

    // ======================================
    // 餐厅 CRUD & 可用性
    // ======================================

    // 1. 创建餐厅 (POST)
    @PostMapping
    public ResponseEntity<RestaurantResponse> createRestaurant(@Valid @RequestBody RestaurantRequest request) {
        RestaurantResponse response = restaurantService.createRestaurant(request);
        return new ResponseEntity<>(response, HttpStatus.CREATED);
    }

    // 2. 获取所有餐厅 (GET)
    @GetMapping
    public ResponseEntity<List<RestaurantResponse>> getAllRestaurants() {
        List<RestaurantResponse> restaurants = restaurantService.getAllRestaurants();
        return ResponseEntity.ok(restaurants);
    }

    // 3. 获取单个餐厅 (GET)
    @GetMapping("/{id}")
    public ResponseEntity<RestaurantResponse> getRestaurantById(@PathVariable Long id) {
        RestaurantResponse response = restaurantService.getRestaurantById(id);
        return ResponseEntity.ok(response);
    }

    // 4. 查询可用性 (GET /api/restaurants/{id}/availability)
    @GetMapping("/{id}/availability")
    public ResponseEntity<AvailabilityResponse> checkAvailability(
            @PathVariable Long id,
            @RequestParam LocalDate date) {
        AvailabilityResponse response = reservationService.checkAvailability(id, date);
        return ResponseEntity.ok(response);
    }

    // ======================================
    // 桌位管理 (Table Management)
    // ======================================

    // 5. 创建桌位 (POST /api/restaurants/{id}/tables) - 修复 404 错误
    @PostMapping("/{restaurantId}/tables")
    public ResponseEntity<TableResponse> createTable(
            @PathVariable Long restaurantId,
            @Valid @RequestBody TableRequest request) {
        TableResponse response = restaurantService.createTable(restaurantId, request);
        return new ResponseEntity<>(response, HttpStatus.CREATED); // 返回 201 Created
    }
}