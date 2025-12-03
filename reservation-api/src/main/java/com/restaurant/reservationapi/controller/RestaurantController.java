package com.restaurant.reservationapi.controller;

import com.restaurant.reservationapi.dto.response.RestaurantResponse;
import com.restaurant.reservationapi.dto.response.ReviewResponse;
import com.restaurant.reservationapi.service.RestaurantService;
import com.restaurant.reservationapi.service.ReviewService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/restaurants")
@RequiredArgsConstructor
public class RestaurantController {

    private final RestaurantService restaurantService;
    private final ReviewService reviewService;

    @GetMapping
    public ResponseEntity<Page<RestaurantResponse>> getAllRestaurants(Pageable pageable) {
        return ResponseEntity.ok(restaurantService.getAllRestaurants(pageable));
    }

    @GetMapping("/{id}")
    public ResponseEntity<RestaurantResponse> getRestaurantById(@PathVariable Long id) {
        return ResponseEntity.ok(restaurantService.getRestaurantById(id));
    }

    @GetMapping("/{id}/reviews")
    public ResponseEntity<List<ReviewResponse>> getRestaurantReviews(@PathVariable Long id) {
        return ResponseEntity.ok(reviewService.getRestaurantReviews(id));
    }
}