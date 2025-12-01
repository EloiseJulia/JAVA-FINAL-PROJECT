package com.restaurant.controller;

import com.restaurant.dto.request.CreateReviewRequest;
import com.restaurant.dto.response.ReviewResponse;
import com.restaurant.entity.Review;
import com.restaurant.service.ReviewService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/restaurants/{restaurantId}/reviews")
public class ReviewController {

    private final ReviewService reviewService;

    public ReviewController(ReviewService reviewService) {
        this.reviewService = reviewService;
    }

    @PostMapping
    public ReviewResponse create(
            @PathVariable Long restaurantId,
            @Valid @RequestBody CreateReviewRequest request
    ) {
        Review review = reviewService.createReview(
                restaurantId,
                request.reservationId(),
                request.rating(),
                request.comment()
        );
        return toResponse(review);
    }

    @GetMapping
    public List<ReviewResponse> list(@PathVariable Long restaurantId) {
        return reviewService
                .getReviewsForRestaurant(restaurantId)
                .stream()
                .map(this::toResponse)
                .toList();
    }

    private ReviewResponse toResponse(Review review) {
        ReviewResponse response = new ReviewResponse();
        response.setId(review.getId());
        response.setRating(review.getRating());
        response.setComment(review.getComment());
        response.setCreatedAt(review.getCreatedAt().toString());
        return response;
    }
}


