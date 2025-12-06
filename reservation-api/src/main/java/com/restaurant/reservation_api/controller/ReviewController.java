package com.restaurant.reservation_api.controller;

import com.restaurant.reservation_api.dto.request.CreateReviewRequest;
import com.restaurant.reservation_api.dto.response.ReviewResponse;
import com.restaurant.reservation_api.model.Review;
import com.restaurant.reservation_api.service.ReviewService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/reviews")
public class ReviewController {
    private final ReviewService reviewService;

    public ReviewController(ReviewService reviewService) {
        this.reviewService = reviewService;
    }

    @PostMapping
    public ResponseEntity<ReviewResponse> createReview(@Valid @RequestBody CreateReviewRequest request) {
        Review created = reviewService.createReview(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(ReviewResponse.fromEntity(created));
    }

    @GetMapping("/restaurant/{restaurantId}")
    public ResponseEntity<List<ReviewResponse>> getReviewsByRestaurant(@PathVariable Long restaurantId) {
        return ResponseEntity.ok(reviewService.getReviewsByRestaurant(restaurantId));
    }
}