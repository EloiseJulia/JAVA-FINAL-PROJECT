package com.restaurant.reservation_api.controller;

import com.restaurant.reservation_api.dto.request.CreateReviewRequest;
import com.restaurant.reservation_api.dto.request.ReviewRequestWithoutRestaurantId;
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
@RequestMapping("/api/restaurants")
@RequiredArgsConstructor
@Tag(name = "Restaurant Reviews", description = "Restaurant review management endpoints")
public class RestaurantReviewController {

    private final ReviewService reviewService;

    @GetMapping("/{restaurantId}/reviews")
    @Operation(summary = "Get all reviews for a restaurant")
    public ResponseEntity<List<ReviewResponse>> getRestaurantReviews(
            @PathVariable Long restaurantId) {
        List<ReviewResponse> reviews = reviewService.getRestaurantReviews(restaurantId);
        return ResponseEntity.ok(reviews);
    }

    @PostMapping("/{restaurantId}/reviews")
    @ResponseStatus(HttpStatus.CREATED)
    @PreAuthorize("hasRole('CUSTOMER')")
    @Operation(summary = "Create a new review for a restaurant", 
               security = @SecurityRequirement(name = "Bearer Authentication"))
    public ResponseEntity<ReviewResponse> createReviewForRestaurant(
            @AuthenticationPrincipal com.restaurant.reservation_api.model.User user,
            @PathVariable Long restaurantId,
            @Valid @RequestBody ReviewRequestWithoutRestaurantId request) {
        Long customerId = user.getCustomer().getId();
        
        CreateReviewRequest createReviewRequest = new CreateReviewRequest(
            restaurantId,
            request.rating(),
            request.comment()
        );
        
        ReviewResponse response = reviewService.createReview(customerId, createReviewRequest);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }
}