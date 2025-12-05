package com.restaurant.reservation_api.service;

import com.restaurant.reservation_api.dto.request.CreateReviewRequest;
import com.restaurant.reservation_api.dto.response.RestaurantReviewSummary;
import com.restaurant.reservation_api.dto.response.ReviewResponse;
import com.restaurant.reservation_api.entity.Reservation;
import com.restaurant.reservation_api.entity.ReservationStatus;
import com.restaurant.reservation_api.entity.Review;
import com.restaurant.reservation_api.exception.BusinessException;
import com.restaurant.reservation_api.exception.ResourceNotFoundException;
import com.restaurant.reservation_api.repository.ReservationRepository;
import com.restaurant.reservation_api.repository.ReviewRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;

@Service
public class ReviewService {

    private final ReviewRepository reviewRepository;
    private final ReservationRepository reservationRepository;

    public ReviewService(ReviewRepository reviewRepository, ReservationRepository reservationRepository) {
        this.reviewRepository = reviewRepository;
        this.reservationRepository = reservationRepository;
    }

    // 1. 创建评论
    @Transactional
    public Review createReview(CreateReviewRequest request) {
        // 查找预约
        Reservation reservation = reservationRepository.findById(Objects.requireNonNull(request.getReservationId()))
                .orElseThrow(() -> new ResourceNotFoundException("Reservation not found"));

        // 核心规则 A：只有 COMPLETED 的预约能评论
        if (reservation.getStatus() != ReservationStatus.COMPLETED) {
            throw new BusinessException("You can only review completed reservations.");
        }

        // ✅ 核心规则 B：防止重复评论 (New!)
        if (reviewRepository.existsByReservationId(request.getReservationId())) {
            throw new BusinessException("This reservation has already been reviewed.");
        }

        Review review = new Review();
        review.setReservation(reservation);
        review.setRating(request.getRating());
        review.setComment(request.getComment());

        return reviewRepository.save(review);
    }

    // 2. 获取某餐厅的评论汇总 (含均分)
    public RestaurantReviewSummary getReviewsByRestaurant(Long restaurantId) {
        // ✅ 使用新的、简洁的查询方法
        List<Review> reviews = reviewRepository.findByRestaurantId(restaurantId);

        List<ReviewResponse> reviewDtos = reviews.stream()
                .map(ReviewResponse::new)
                .collect(Collectors.toList());

        // 计算均分
        double average = reviews.stream()
                .mapToInt(Review::getRating)
                .average()
                .orElse(0.0);
        
        // 保留一位小数
        average = Math.round(average * 10.0) / 10.0;

        return new RestaurantReviewSummary(average, reviewDtos);
    }
}