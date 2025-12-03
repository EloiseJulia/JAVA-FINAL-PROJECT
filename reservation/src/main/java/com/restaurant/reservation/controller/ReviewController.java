// src/main/java/com/reservation/system/controller/ReviewController.java

package com.restaurant.reservation.controller;

import com.restaurant.reservation.dto.review.ReviewRequestDTO;
import com.restaurant.reservation.dto.review.ReviewResponseDTO;
import com.restaurant.reservation.service.ReviewService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/reservations")
public class ReviewController {

    private final ReviewService reviewService;

    @Autowired
    public ReviewController(ReviewService reviewService) {
        this.reviewService = reviewService;
    }

    /**
     * POST /api/reservations/{reservationId}/reviews
     * 允许顾客对已完成的预订进行点评，并触发平均分的计算。
     */
    @PostMapping("/{reservationId}/reviews")
    public ResponseEntity<ReviewResponseDTO> createReview(
            @PathVariable Long reservationId,
            @Valid @RequestBody ReviewRequestDTO reviewRequestDTO) {

        // Controller 只负责接收请求和 DTO 转换。
        // 所有业务逻辑 (检查是否完成、是否已点评、计算评分) 都在 Service 层处理。
        ReviewResponseDTO response = reviewService.createReview(reservationId, reviewRequestDTO);

        return new ResponseEntity<>(response, HttpStatus.CREATED);
    }

    // 提示: 获取平均分的 GET 请求应放在 RestaurantController 中，
    // 因为平均分是餐厅的属性，您只需要确保 RestaurantResponseDTO 中包含 averageRating 即可。
}