package com.restaurant.restaurant_api.controller;

import com.restaurant.restaurant_api.dto.request.review.CreateReviewRequest;
import com.restaurant.restaurant_api.dto.request.review.UpdateReviewRequest;
import com.restaurant.restaurant_api.dto.response.review.ReviewResponse;
import com.restaurant.restaurant_api.dto.response.review.ReviewSummaryResponse;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * Controller for review management operations
 */
@RestController
@RequestMapping("/api/reviews")
public class ReviewController {

    @GetMapping("/restaurant/{restaurantId}")
    public ResponseEntity<List<ReviewSummaryResponse>> getRestaurantReviews(
            @PathVariable Long restaurantId) {
        return ResponseEntity.status(HttpStatus.NOT_IMPLEMENTED).build();
    }

    @GetMapping("/customer/{customerId}")
    public ResponseEntity<List<ReviewSummaryResponse>> getCustomerReviews(
            @PathVariable Long customerId) {
        return ResponseEntity.status(HttpStatus.NOT_IMPLEMENTED).build();
    }

    @GetMapping("/{id}")
    public ResponseEntity<ReviewResponse> getReviewById(
            @PathVariable Long id) {
        return ResponseEntity.status(HttpStatus.NOT_IMPLEMENTED).build();
    }

    @PostMapping
    public ResponseEntity<ReviewResponse> createReview(
            @Valid @RequestBody CreateReviewRequest request) {
        return ResponseEntity.status(HttpStatus.NOT_IMPLEMENTED).build();
    }

    @PutMapping("/{id}")
    public ResponseEntity<ReviewResponse> updateReview(
            @PathVariable Long id,
            @Valid @RequestBody UpdateReviewRequest request) {
        return ResponseEntity.status(HttpStatus.NOT_IMPLEMENTED).build();
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteReview(
            @PathVariable Long id) {
        return ResponseEntity.status(HttpStatus.NOT_IMPLEMENTED).build();
    }

    @GetMapping("/restaurant/{restaurantId}/average-rating")
    public ResponseEntity<Double> getRestaurantAverageRating(
            @PathVariable Long restaurantId) {
        return ResponseEntity.status(HttpStatus.NOT_IMPLEMENTED).build();
    }
}