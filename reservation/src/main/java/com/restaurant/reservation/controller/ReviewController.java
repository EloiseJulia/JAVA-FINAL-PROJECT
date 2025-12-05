package com.restaurant.reservation.controller;

import com.restaurant.reservation.dto.request.CreateReviewRequest;
import com.restaurant.reservation.dto.response.ReviewResponse;
import com.restaurant.reservation.service.ReviewService;
import jakarta.validation.Valid;
import java.util.List;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/reviews")
public class ReviewController {

    private final ReviewService reviewService;

    public ReviewController(ReviewService reviewService) {
        this.reviewService = reviewService;
    }

    @PostMapping
    public ResponseEntity<ReviewResponse> create(@RequestParam Long customerId,
                                                 @Valid @RequestBody CreateReviewRequest request) {
        ReviewResponse response = reviewService.createReview(customerId, request);
        return ResponseEntity.status(201).body(response);
    }

    @GetMapping
    public List<ReviewResponse> list(@RequestParam(required = false) Long restaurantId,
                                     @RequestParam(required = false) Long customerId,
                                     @RequestParam(required = false) Long reservationId) {
        return reviewService.listReviews(restaurantId, customerId, reservationId);
    }

    @GetMapping("/restaurant/{id}")
    public List<ReviewResponse> listByRestaurant(@PathVariable Long id) {
        return reviewService.listByRestaurant(id);
    }

    @GetMapping("/customer/{id}")
    public List<ReviewResponse> listByCustomer(@PathVariable Long id) {
        return reviewService.listByCustomer(id);
    }
}
