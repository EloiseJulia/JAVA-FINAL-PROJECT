package com._3.demoreservation_api.controller;

import com._3.demoreservation_api.dto.CreateRestaurantRequest;
import com._3.demoreservation_api.dto.CreateTableRequest;
import com._3.demoreservation_api.dto.RestaurantResponse;
import com._3.demoreservation_api.dto.TableResponse;
import com._3.demoreservation_api.service.RestaurantService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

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
        return restaurantService.getAllRestaurants();
    }

    @PostMapping
    public ResponseEntity<RestaurantResponse> createRestaurant(
            @Valid @RequestBody CreateRestaurantRequest request) {
        RestaurantResponse created = restaurantService.createRestaurant(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(created);
    }

    @PostMapping("/{id}/tables")
    public ResponseEntity<TableResponse> addTable(
            @PathVariable Long id,
            @Valid @RequestBody CreateTableRequest request) {
        TableResponse table = restaurantService.addTable(id, request);
        return ResponseEntity.status(HttpStatus.CREATED).body(table);
    }
}