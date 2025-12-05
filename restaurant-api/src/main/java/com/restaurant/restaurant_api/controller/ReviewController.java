package com.restaurant.restaurant_api.controller;

import com.restaurant.restaurant_api.dto.CreateReviewRequest;
import com.restaurant.restaurant_api.dto.ReviewResponse;
import com.restaurant.restaurant_api.service.ReviewService;
import jakarta.validation.Valid;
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
    public ResponseEntity<Void> addReview(@Valid @RequestBody CreateReviewRequest request) {
        reviewService.createReview(request);
        return ResponseEntity.ok().build();
    }

    @GetMapping("/{id}")
    public ReviewResponse getReview(@PathVariable Long id) {
        return reviewService.getReviewById(id); // ✅ 使用安全方法
    }
}