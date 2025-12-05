package com.restaurant.reservation_api.controller;

import com.restaurant.reservation_api.dto.CreateReviewRequest;
import com.restaurant.reservation_api.dto.ReviewDTO;
import com.restaurant.reservation_api.service.ReviewService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/reviews")
@Tag(name = "Reviews", description = "评价管理API")
@SecurityRequirement(name = "bearerAuth")
public class ReviewController {
    
    private final ReviewService reviewService;
    
    public ReviewController(ReviewService reviewService) {
        this.reviewService = reviewService;
    }
    
    @PostMapping("/customer/{customerId}")
    @Operation(summary = "创建评价", description = "客户对餐厅进行评价（需要认证，且必须完成过预订）")
    @PreAuthorize("hasRole('USER') or hasRole('ADMIN')")
    public ResponseEntity<ReviewDTO> createReview(@PathVariable Long customerId,
                                                   @Valid @RequestBody CreateReviewRequest request) {
        ReviewDTO review = reviewService.createReview(customerId, request);
        return new ResponseEntity<>(review, HttpStatus.CREATED);
    }
    
    @GetMapping("/restaurant/{restaurantId}")
    @Operation(summary = "获取餐厅评价", description = "获取指定餐厅的所有评价")
    public ResponseEntity<List<ReviewDTO>> getRestaurantReviews(@PathVariable Long restaurantId) {
        List<ReviewDTO> reviews = reviewService.getRestaurantReviews(restaurantId);
        return ResponseEntity.ok(reviews);
    }
}

