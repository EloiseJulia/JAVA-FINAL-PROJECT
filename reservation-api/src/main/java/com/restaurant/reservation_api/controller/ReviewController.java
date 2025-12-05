package com.restaurant.reservation_api.controller;

import com.restaurant.reservation_api.dto.request.CreateReviewRequest;
import com.restaurant.reservation_api.dto.response.ReviewResponse;
import com.restaurant.reservation_api.service.ReviewService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/reviews")
@RequiredArgsConstructor
@Tag(name = "Reviews", description = "Review management endpoints")
public class ReviewController {

    private final ReviewService reviewService;

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @PreAuthorize("hasRole('CUSTOMER')")
    @Operation(summary = "Create a new review", security = @SecurityRequirement(name = "Bearer Authentication"))
    public ResponseEntity<ReviewResponse> createReview(
            @AuthenticationPrincipal com.restaurant.reservation_api.model.User user,
            @Valid @RequestBody CreateReviewRequest request) {
        Long customerId = user.getCustomer().getId();
        ReviewResponse response = reviewService.createReview(customerId, request);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @GetMapping("/restaurant/{restaurantId}")
    @Operation(summary = "Get restaurant reviews")
    public ResponseEntity<List<ReviewResponse>> getRestaurantReviews(
            @PathVariable Long restaurantId) {
        List<ReviewResponse> reviews = reviewService.getRestaurantReviews(restaurantId);
        return ResponseEntity.ok(reviews);
    }

    @GetMapping("/customer")
    @PreAuthorize("hasRole('CUSTOMER')")
    @Operation(summary = "Get customer reviews", security = @SecurityRequirement(name = "Bearer Authentication"))
    public ResponseEntity<List<ReviewResponse>> getCustomerReviews(
            @AuthenticationPrincipal com.restaurant.reservation_api.model.User user) {
        Long customerId = user.getCustomer().getId();
        List<ReviewResponse> reviews = reviewService.getCustomerReviews(customerId);
        return ResponseEntity.ok(reviews);
    }

    @GetMapping("/{reviewId}")
    @Operation(summary = "Get review by ID")
    public ResponseEntity<ReviewResponse> getReview(@PathVariable Long reviewId) {
        ReviewResponse review = reviewService.getReviewById(reviewId);
        return ResponseEntity.ok(review);
    }

    @PutMapping("/{reviewId}")
    @PreAuthorize("hasRole('CUSTOMER')")
    @Operation(summary = "Update review", security = @SecurityRequirement(name = "Bearer Authentication"))
    public ResponseEntity<ReviewResponse> updateReview(
            @AuthenticationPrincipal com.restaurant.reservation_api.model.User user,
            @PathVariable Long reviewId,
            @Valid @RequestBody CreateReviewRequest request) {
        Long customerId = user.getCustomer().getId();
        ReviewResponse response = reviewService.updateReview(reviewId, customerId, request);
        return ResponseEntity.ok(response);
    }

    @DeleteMapping("/{reviewId}")
    @PreAuthorize("hasRole('CUSTOMER')")
    @Operation(summary = "Delete review", security = @SecurityRequirement(name = "Bearer Authentication"))
    public ResponseEntity<Void> deleteReview(
            @AuthenticationPrincipal com.restaurant.reservation_api.model.User user,
            @PathVariable Long reviewId) {
        Long customerId = user.getCustomer().getId();
        reviewService.deleteReview(reviewId, customerId);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/restaurant/{restaurantId}/rating")
    @Operation(summary = "Get restaurant average rating")
    public ResponseEntity<Double> getRestaurantRating(@PathVariable Long restaurantId) {
        Double rating = reviewService.getRestaurantAverageRating(restaurantId);
        return ResponseEntity.ok(rating);
    }
}