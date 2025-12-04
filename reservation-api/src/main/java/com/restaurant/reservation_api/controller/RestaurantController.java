package com.restaurant.reservation_api.controller;

import com.restaurant.reservation_api.dto.request.RestaurantRequestDto;
import com.restaurant.reservation_api.dto.response.RestaurantResponseDto;
import com.restaurant.reservation_api.service.RestaurantService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/restaurants")
public class RestaurantController {

    @Autowired
    private RestaurantService restaurantService;

    @PostMapping
    public ResponseEntity<RestaurantResponseDto> createRestaurant(@Valid @RequestBody RestaurantRequestDto dto) {
        RestaurantResponseDto response = restaurantService.createRestaurant(dto);
        return new ResponseEntity<>(response, HttpStatus.CREATED);
    }

    @GetMapping
    public ResponseEntity<List<RestaurantResponseDto>> getAllRestaurants() {
        List<RestaurantResponseDto> responses = restaurantService.getAllRestaurants();
        return new ResponseEntity<>(responses, HttpStatus.OK);
    }

    @GetMapping("/{id}")
    public ResponseEntity<RestaurantResponseDto> getRestaurant(@PathVariable Long id) {
        RestaurantResponseDto response = restaurantService.getRestaurantById(id);
        return new ResponseEntity<>(response, HttpStatus.OK);
    }

    // TODO: 添加GET /{id}/availability?date=YYYY-MM-DD检查可用性（需在服务层添加方法）
}