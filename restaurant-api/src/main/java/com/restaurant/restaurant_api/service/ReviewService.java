// src/main/java/com/restaurant/restaurant_api/service/ReviewService.java
package com.restaurant.restaurant_api.service;

import com.restaurant.restaurant_api.dto.CreateReviewRequest; // ← 确保导入
import com.restaurant.restaurant_api.dto.ReviewResponse;
import com.restaurant.restaurant_api.exception.ConflictException;
import com.restaurant.restaurant_api.exception.ResourceNotFoundException;
import com.restaurant.restaurant_api.exception.ValidationException;
import com.restaurant.restaurant_api.model.*;
import com.restaurant.restaurant_api.repository.ReviewRepository;
import com.restaurant.restaurant_api.repository.ReservationRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class ReviewService {

    private final ReviewRepository reviewRepository;
    private final ReservationRepository reservationRepository;
    private final CustomerService customerService;
    private final RestaurantService restaurantService;

    public ReviewService(ReviewRepository reviewRepository,
            ReservationRepository reservationRepository,
            CustomerService customerService,
            RestaurantService restaurantService) {
        this.reviewRepository = reviewRepository;
        this.reservationRepository = reservationRepository;
        this.customerService = customerService;
        this.restaurantService = restaurantService;
    }

    @Transactional
    public ReviewResponse createReview(CreateReviewRequest request) {
        Customer customer = customerService.getCustomerById(request.customerId());
        Restaurant restaurant = restaurantService.getRestaurantEntityById(request.restaurantId());

        // ✅ 关键：验证客户是否已完成该餐厅的预约
        boolean hasCompletedReservation = reservationRepository.existsByCustomerIdAndRestaurantIdAndStatus(
                request.customer() == null ? request.customerId() : request.customerId(),
                restaurant.getId(),
                ReservationStatus.COMPLETED);

        if (!hasCompletedReservation) {
            throw new ValidationException(
                    "You must complete a reservation at this restaurant before leaving a review");
        }

        // ✅ 防止重复评价（可选但推荐）
        if (reviewRepository.existsByCustomerIdAndRestaurantId(customer.getId(), restaurant.getId())) {
            throw new ConflictException("You have already reviewed this restaurant");
        }

        // ✅ 保存评价
        Review review = new Review();
        review.setCustomer(customer);
        review.setRestaurant(restaurant);
        review.setRating(request.rating());
        review.setComment(request.comment());
        review = reviewRepository.save(review);

        return toResponse(review);
    }

    public ReviewResponse getReviewById(Long id) {
        Review review = reviewRepository.findWithCustomerAndRestaurantById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Review not found"));
        return toResponse(review);
    }

    private ReviewResponse toResponse(Review review) {
        return new ReviewResponse(
                review.getId(),
                review.getCustomer().getName(), // ✅ 现在安全
                review.getRestaurant().getName(), // ✅ 现在安全
                review.getRating(),
                review.getComment(),
                review.getCreatedAt());
    }
}