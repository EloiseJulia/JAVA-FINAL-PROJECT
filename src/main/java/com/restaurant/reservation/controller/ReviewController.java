package com.restaurant.reservation.controller;

import com.restaurant.reservation.dto.request.CreateReviewRequest;
import com.restaurant.reservation.dto.response.ReviewResponse;
import com.restaurant.reservation.service.ReviewService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/reviews")
@Tag(name = "Reviews", description = "Review management endpoints")
public class ReviewController {

    private final ReviewService reviewService;

    public ReviewController(ReviewService reviewService) {
        this.reviewService = reviewService;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "Create a review", description = "Create a review for a completed reservation")
    public ReviewResponse createReview(@Valid @RequestBody CreateReviewRequest request) {
        return reviewService.createReview(request);
    }

    @GetMapping("/restaurant/{restaurantId}")
    @Operation(summary = "Get restaurant reviews", description = "Get all reviews for a specific restaurant")
    public List<ReviewResponse> getRestaurantReviews(@PathVariable Long restaurantId) {
        return reviewService.getRestaurantReviews(restaurantId);
    }
}

