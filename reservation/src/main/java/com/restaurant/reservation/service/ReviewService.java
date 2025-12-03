package com.restaurant.reservation.service;

import com.restaurant.reservation.dto.review.ReviewRequestDTO;
import com.restaurant.reservation.dto.review.ReviewResponseDTO;
import com.restaurant.reservation.entity.Review;
import com.restaurant.reservation.entity.Reservation;
import com.restaurant.reservation.entity.Restaurant;
import com.restaurant.reservation.entity.ReservationStatus; // <<< 修正：保留此导入
import com.restaurant.reservation.exception.ResourceConflictException;
import com.restaurant.reservation.exception.ResourceNotFoundException;
import com.restaurant.reservation.exception.ValidationException;
import com.restaurant.reservation.repository.ReservationRepository;
import com.restaurant.reservation.repository.RestaurantRepository;
import com.restaurant.reservation.repository.ReviewRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

@Service
public class ReviewService {

    private final ReviewRepository reviewRepository;
    private final ReservationRepository reservationRepository;
    private final RestaurantRepository restaurantRepository;

    // 假设每笔预订时长为 90 分钟 (1.5 小时) - 用于检查预订是否“已完成”
    private static final int RESERVATION_DURATION_MINUTES = 90;

    @Autowired
    public ReviewService(
            ReviewRepository reviewRepository,
            ReservationRepository reservationRepository,
            RestaurantRepository restaurantRepository) {
        this.reviewRepository = reviewRepository;
        this.reservationRepository = reservationRepository;
        this.restaurantRepository = restaurantRepository;
    }

    /**
     * 创建点评的核心业务方法 (Bonus 3)。
     * 1. 验证预订资格 (已完成、未取消、未点评)。
     * 2. 创建并保存 Review。
     * 3. 更新餐厅的平均评分。
     */
    @Transactional
    public ReviewResponseDTO createReview(Long reservationId, ReviewRequestDTO reviewDto) {
        // 1. 查找预订 (404 Not Found Check)
        Reservation reservation = reservationRepository.findById(reservationId)
                .orElseThrow(() -> new ResourceNotFoundException("Reservation not found with ID: " + reservationId));

        // 2. 核心业务校验 (检查是否已完成, 是否已点评, 是否已取消)
        checkReviewEligibility(reservation);

        // 3. 检查是否已被点评 (409 Conflict Check)
        if (reviewRepository.existsByReservationId(reservationId)) { // 使用 existsBy... 更高效
            throw new ResourceConflictException("Reservation with ID " + reservationId + " has already been reviewed.");
        }

        // 4. 创建并保存 Review
        Review review = new Review();
        review.setRating(reviewDto.getRating());
        review.setComment(reviewDto.getComment());
        review.setReservation(reservation);
        // 通过 Reservation -> Table -> Restaurant 关联到餐厅
        review.setRestaurant(reservation.getTable().getRestaurant());

        Review savedReview = reviewRepository.save(review);

        // 5. 更新餐厅的平均评分 (Bonus 3 评分要求)
        updateRestaurantAverageRating(savedReview.getRestaurant().getId(), savedReview.getRating());

        return convertToResponseDTO(savedReview);
    }

    /**
     * 校验预订是否满足点评条件 (核心业务逻辑)。
     * 1. 状态不能是 CANCELLED。
     * 2. 预订必须是已完成 (COMPLETED) 的。
     */
    private void checkReviewEligibility(Reservation reservation) {
        // 检查状态：不允许点评已取消的预订
        if (reservation.getStatus() == ReservationStatus.CANCELLED) {
            throw new ValidationException("Cannot review a cancelled reservation.");
        }

        // 检查时间：预订时间 + 90 分钟 (Duration) 必须在当前时间之前。
        // ✅ 修正：使用正确的 Getter 方法名称
        LocalDateTime bookingStart = LocalDateTime.of(reservation.getReservationDate(),
                reservation.getReservationTime());
        LocalDateTime bookingEnd = bookingStart.plusMinutes(RESERVATION_DURATION_MINUTES);
        LocalDateTime now = LocalDateTime.now();

        if (bookingEnd.isAfter(now)) {
            // 抛出 ValidationException (400 Bad Request) 提示预订未完成
            throw new ValidationException(
                    "Reservation has not been completed yet. It ends at " + bookingEnd.toLocalTime());
        }
    }

    /**
     * 更新餐厅的平均评分和点评总数 (Bonus 3 评分要求)。
     */
    private void updateRestaurantAverageRating(Long restaurantId, Integer newRating) {
        Restaurant restaurant = restaurantRepository.findById(restaurantId)
                .orElseThrow(() -> new ResourceNotFoundException("Restaurant not found for rating update."));

        // 获取当前总评分和总数
        double currentAvg = restaurant.getAverageRating();
        int currentCount = restaurant.getReviewCount();

        // 重新计算总分和新平均分
        double totalScore = currentAvg * currentCount;
        int newCount = currentCount + 1;
        totalScore += newRating;

        double newAverage = totalScore / newCount;

        // 专业的做法：四舍五入到两位小数
        double roundedAverage = Math.round(newAverage * 100.0) / 100.0;

        // 更新并保存
        restaurant.setAverageRating(roundedAverage);
        restaurant.setReviewCount(newCount);

        restaurantRepository.save(restaurant);
    }

    // DTO 转换方法
    private ReviewResponseDTO convertToResponseDTO(Review review) {
        ReviewResponseDTO dto = new ReviewResponseDTO();
        dto.setId(review.getId());
        dto.setRating(review.getRating());
        dto.setComment(review.getComment());
        dto.setReservationId(review.getReservation().getId());
        dto.setRestaurantId(review.getRestaurant().getId());
        return dto;
    }
}