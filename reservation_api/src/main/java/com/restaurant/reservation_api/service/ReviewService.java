package com.restaurant.reservation_api.service;

import com.restaurant.reservation_api.exception.BusinessException;
import com.restaurant.reservation_api.exception.ResourceNotFoundException;
import com.restaurant.reservation_api.model.dto.ReviewRequestDTO;
import com.restaurant.reservation_api.model.entity.Reservation;
import com.restaurant.reservation_api.model.entity.Review;
import com.restaurant.reservation_api.model.enums.ReservationStatus;
import com.restaurant.reservation_api.repository.ReservationRepository;
import com.restaurant.reservation_api.repository.ReviewRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class ReviewService {

    private final ReviewRepository reviewRepository;
    private final ReservationRepository reservationRepository;

    public ReviewService(ReviewRepository reviewRepository, ReservationRepository reservationRepository) {
        this.reviewRepository = reviewRepository;
        this.reservationRepository = reservationRepository;
    }

    @Transactional
    public Review addReview(ReviewRequestDTO request) {
        // 1. 查找预订
        Reservation reservation = reservationRepository.findById(request.getReservationId())
                .orElseThrow(() -> new ResourceNotFoundException("Reservation not found"));

        // 2. 验证业务规则：只有 COMPLETED 的预订才能评论
        // 注意：为了测试方便，你可以在这里允许 CONFIRMED 状态，或者先去数据库把状态改成 COMPLETED
        if (reservation.getStatus() != ReservationStatus.COMPLETED) {
            throw new BusinessException("Only COMPLETED reservations can be reviewed.");
        }
        // ✨ 3. [新增] 检查是否已经评论过 (防止重复评论)
        // 注意：您需要在 ReviewRepository 里加一个 existsByReservationId 方法
        if (reviewRepository.existsByReservationId(request.getReservationId())) {
            throw new BusinessException("You have already reviewed this reservation."); // 这会返回 409 Conflict
        }
        // 4. 创建评论
        Review review = new Review();
        review.setRating(request.getRating());
        review.setComment(request.getComment());
        review.setReservation(reservation);
        review.setCustomer(reservation.getCustomer());
        review.setRestaurant(reservation.getTable().getRestaurant());

        return reviewRepository.save(review);
    }

    public Double getRestaurantAverageRating(Long restaurantId) {
        return reviewRepository.getAverageRating(restaurantId);
    }
}