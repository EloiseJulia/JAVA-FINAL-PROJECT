package com.restaurant.reservation_api.controller;

import com.restaurant.reservation_api.dto.request.CreateReviewRequest;
import com.restaurant.reservation_api.dto.response.ReviewResponse;
import com.restaurant.reservation_api.exception.ResourceNotFoundException;
import com.restaurant.reservation_api.exception.UnauthorizedException;
import com.restaurant.reservation_api.model.entity.Customer;
import com.restaurant.reservation_api.model.entity.User;
import com.restaurant.reservation_api.model.enums.Role;
import com.restaurant.reservation_api.service.CustomerService;
import com.restaurant.reservation_api.service.ReviewService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/reviews")
public class ReviewController {

    private final ReviewService reviewService;
    private final CustomerService customerService;

    public ReviewController(ReviewService reviewService, CustomerService customerService) {
        this.reviewService = reviewService;
        this.customerService = customerService;
    }

    /**
     * Creates a review for a completed reservation.
     * Extracts customer ID from the authenticated user's email instead of request body.
     * This ensures users can only create reviews for their own reservations.
     */
    @PostMapping
    public ResponseEntity<ReviewResponse> createReview(
            @Valid @RequestBody CreateReviewRequest request,
            @AuthenticationPrincipal User currentUser) {
        // Extract customer ID from authenticated user's email
        Customer customer = customerService.getCustomerByEmail(currentUser.getEmail())
                .orElseThrow(() -> new com.restaurant.reservation_api.exception.ResourceNotFoundException(
                        "Customer not found for email: " + currentUser.getEmail()));
        
        ReviewResponse response = reviewService.createReview(request, customer.getId());
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @GetMapping("/restaurants/{restaurantId}")
    public ResponseEntity<List<ReviewResponse>> getReviewsByRestaurant(@PathVariable Long restaurantId) {
        List<ReviewResponse> reviews = reviewService.getReviewsByRestaurant(restaurantId);
        return ResponseEntity.ok(reviews);
    }

    /**
     * Gets all reviews for a customer.
     * Validates that the authenticated user's email matches the customer's email.
     */
    @GetMapping("/customers/{customerId}")
    public ResponseEntity<List<ReviewResponse>> getReviewsByCustomer(
            @PathVariable Long customerId,
            @AuthenticationPrincipal User currentUser) {
        validateCustomerOwnership(customerId, currentUser);
        List<ReviewResponse> reviews = reviewService.getReviewsByCustomer(customerId);
        return ResponseEntity.ok(reviews);
    }

    /**
     * Validates that the customer belongs to the authenticated user by comparing emails.
     * ADMIN users can access any customer's resources.
     */
    private void validateCustomerOwnership(Long customerId, User currentUser) {
        // ADMIN users can access any customer's resources
        if (currentUser.getRole() == Role.ADMIN) {
            return;
        }
        
        Customer customer = customerService.getCustomerEntity(customerId);
        if (!customer.getEmail().equals(currentUser.getEmail())) {
            throw new UnauthorizedException("Cannot access resources for other customers");
        }
    }
}

