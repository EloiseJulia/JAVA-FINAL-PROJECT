package com.restaurant.reservation_api.controller;

import com.restaurant.reservation_api.dto.request.CreateReviewRequest;
import com.restaurant.reservation_api.dto.response.RestaurantReviewSummary;
import com.restaurant.reservation_api.dto.response.ReviewResponse;
import com.restaurant.reservation_api.entity.Review;
import com.restaurant.reservation_api.service.ReviewService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/reviews")
public class ReviewController {

    private final ReviewService reviewService;

    public ReviewController(ReviewService reviewService) {
        this.reviewService = reviewService;
    }

    @PostMapping
    public ResponseEntity<ReviewResponse> createReview(@Valid @RequestBody CreateReviewRequest request) {
        Review review = reviewService.createReview(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(new ReviewResponse(review));
    }    // 1. Post a comment

    @GetMapping("/restaurant/{restaurantId}")
    public ResponseEntity<RestaurantReviewSummary> getRestaurantReviews(@PathVariable Long restaurantId) {
        return ResponseEntity.ok(reviewService.getReviewsByRestaurant(restaurantId));
    }    // 2. Get restaurant reviews (including average rating)
}