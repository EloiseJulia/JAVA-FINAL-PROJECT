package com.restaurant.controller;

import com.restaurant.dto.request.CreateReviewRequest;
import com.restaurant.dto.response.ReviewResponse;
import com.restaurant.service.ReviewService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/reviews")
@Tag(name = "Reviews", description = "Restaurant review and rating APIs")
public class ReviewController {
    
    private final ReviewService reviewService;
    
    public ReviewController(ReviewService reviewService) {
        this.reviewService = reviewService;
    }
    
    @PostMapping
    @Operation(
        summary = "Create a review",
        description = "Create a review for a restaurant. Only customers who completed a reservation can review. Rating must be 1-5 stars."
    )
    @ApiResponses(value = {
        @ApiResponse(responseCode = "201", description = "Review created successfully"),
        @ApiResponse(responseCode = "400", description = "Validation error (reservation not completed, invalid rating)", content = @Content),
        @ApiResponse(responseCode = "404", description = "Reservation not found", content = @Content),
        @ApiResponse(responseCode = "409", description = "Review already exists for this reservation", content = @Content)
    })
    @PreAuthorize("hasRole('USER') or hasRole('ADMIN')")
    public ResponseEntity<ReviewResponse> createReview(
        @Valid @RequestBody CreateReviewRequest request,
        Authentication authentication
    ) {
        Long customerId = getCustomerIdFromAuth(authentication);
        ReviewResponse response = reviewService.createReview(request, customerId);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }
    
    @GetMapping("/restaurants/{restaurantId}")
    @Operation(
        summary = "Get restaurant reviews",
        description = "Retrieve all reviews for a specific restaurant"
    )
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Reviews retrieved successfully"),
        @ApiResponse(responseCode = "404", description = "Restaurant not found", content = @Content)
    })
    public ResponseEntity<List<ReviewResponse>> getRestaurantReviews(
        @Parameter(description = "Restaurant ID", example = "1", required = true)
        @PathVariable Long restaurantId
    ) {
        List<ReviewResponse> reviews = reviewService.getRestaurantReviews(restaurantId);
        return ResponseEntity.ok(reviews);
    }
    
    @GetMapping("/customers/{customerId}")
    @Operation(
        summary = "Get customer reviews",
        description = "Retrieve all reviews written by a specific customer"
    )
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Reviews retrieved successfully"),
        @ApiResponse(responseCode = "404", description = "Customer not found", content = @Content)
    })
    public ResponseEntity<List<ReviewResponse>> getCustomerReviews(
        @Parameter(description = "Customer ID", example = "1", required = true)
        @PathVariable Long customerId
    ) {
        List<ReviewResponse> reviews = reviewService.getCustomerReviews(customerId);
        return ResponseEntity.ok(reviews);
    }
    
    @GetMapping("/restaurants/{restaurantId}/average-rating")
    @Operation(
        summary = "Get average rating",
        description = "Calculate and retrieve the average rating for a restaurant"
    )
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Average rating calculated"),
        @ApiResponse(responseCode = "404", description = "Restaurant not found", content = @Content)
    })
    public ResponseEntity<Double> getAverageRating(
        @Parameter(description = "Restaurant ID", example = "1", required = true)
        @PathVariable Long restaurantId
    ) {
        Double rating = reviewService.getAverageRating(restaurantId);
        return ResponseEntity.ok(rating);
    }
    
    private Long getCustomerIdFromAuth(Authentication authentication) {
        return 1L;
    }
}

