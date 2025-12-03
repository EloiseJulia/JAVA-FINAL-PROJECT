package com.restaurant.controller;

import java.time.LocalDate;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;  // 新增 import
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.restaurant.dto.request.CreateRestaurantRequest;
import com.restaurant.dto.response.AvailableTableResponse;
import com.restaurant.dto.response.RestaurantResponse;  // 确保 import
import com.restaurant.dto.response.RestaurantSummaryResponse;
import com.restaurant.dto.response.TableResponse;
import com.restaurant.service.ReservationService;
import com.restaurant.service.RestaurantService;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/restaurants")
public class RestaurantController {  // 确保 public class 和闭合
    private final RestaurantService restaurantService;
    private final ReservationService reservationService;

    @Autowired
    public RestaurantController(RestaurantService restaurantService, ReservationService reservationService) {
        this.restaurantService = restaurantService;
        this.reservationService = reservationService;
    }

    @PostMapping  // 新增：创建餐厅
    public ResponseEntity<RestaurantResponse> createRestaurant(@Valid @RequestBody CreateRestaurantRequest request) {
        RestaurantResponse response = restaurantService.createRestaurant(request);
        return ResponseEntity.status(201).body(response);
    }

    @GetMapping
    public ResponseEntity<List<RestaurantSummaryResponse>> getAllRestaurants() {
        List<RestaurantSummaryResponse> response = restaurantService.getAllRestaurants();
        return ResponseEntity.ok(response);
    }

    @GetMapping("/{id}")
    public ResponseEntity<RestaurantResponse> getRestaurant(@PathVariable Long id) {
        RestaurantResponse response = restaurantService.getRestaurant(id);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/{id}/tables")
    public ResponseEntity<List<TableResponse>> getTables(@PathVariable Long id) {
        List<TableResponse> response = restaurantService.getTables(id);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/{id}/availability")
    public ResponseEntity<List<AvailableTableResponse>> getAvailability(@PathVariable Long id,
                                                                        @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date) {
        List<AvailableTableResponse> response = reservationService.getAvailability(id, date);
        return ResponseEntity.ok(response);
    }
}