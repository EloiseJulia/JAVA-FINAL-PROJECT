package com.restaurant.reservation_api.controller;

import com.restaurant.reservation_api.model.dto.RestaurantRatingDTO;
import com.restaurant.reservation_api.model.dto.ReviewRequestDTO;
import com.restaurant.reservation_api.model.dto.ReviewResponseDTO; 
import com.restaurant.reservation_api.model.entity.Review;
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
    public ResponseEntity<ReviewResponseDTO> createReview(@Valid @RequestBody ReviewRequestDTO request) {
        Review review = reviewService.addReview(request);
        // 🟢 修改点：包装成 DTO 返回
        return new ResponseEntity<>(new ReviewResponseDTO(review), HttpStatus.CREATED);
    }

@GetMapping("/average/{restaurantId}")
    public ResponseEntity<RestaurantRatingDTO> getAverageRating(@PathVariable Long restaurantId) {
        Double avg = reviewService.getRestaurantAverageRating(restaurantId);
        return ResponseEntity.ok(new RestaurantRatingDTO(restaurantId, avg));
    }
}