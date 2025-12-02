// src/main/java/com/restaurant/restaurant_api/service/ReviewService.java
package com.restaurant.restaurant_api.service;

import com.restaurant.restaurant_api.dto.CreateReviewRequest; // ← 确保导入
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
    public void createReview(CreateReviewRequest request) {
        var customer = customerService.getCustomerById(request.customerId());
        var restaurant = restaurantService.getRestaurantById(request.restaurantId()); // 返回 DTO，但我们需要 ID

        // 检查是否已完成预约
        boolean hasCompleted = reservationRepository.findByCustomerId(customer.getId()).stream()
                .anyMatch(r -> r.getTable().getRestaurant().getId().equals(restaurant.id()) &&
                        r.getStatus() == ReservationStatus.COMPLETED);
        if (!hasCompleted) {
            throw new ValidationException("You must complete a reservation before reviewing");
        }

        // 检查是否已评论
        if (reviewRepository.existsByCustomerIdAndRestaurantId(customer.getId(), restaurant.id())) {
            throw new ValidationException("You have already reviewed this restaurant");
        }

        Review review = new Review();
        review.setCustomer(customer);

        // 手动设置 restaurant（因为从 DTO 拿不到实体）
        Restaurant restaurantEntity = new Restaurant();
        restaurantEntity.setId(restaurant.id()); // 只需 ID
        review.setRestaurant(restaurantEntity);

        review.setRating(request.rating());
        review.setComment(request.comment());
        reviewRepository.save(review);
    }
}