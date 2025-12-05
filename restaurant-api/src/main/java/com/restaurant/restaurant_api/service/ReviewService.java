// src/main/java/com/restaurant/restaurant_api/service/ReviewService.java
package com.restaurant.restaurant_api.service;

import com.restaurant.restaurant_api.dto.CreateReviewRequest;
import com.restaurant.restaurant_api.dto.ReviewResponse;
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

    public ReviewService(
            ReviewRepository reviewRepository,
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

        boolean hasCompleted = reservationRepository.existsCompletedReservation(
                customer.getId(),
                restaurant.getId(),
                ReservationStatus.COMPLETED);
        if (!hasCompleted) {
            throw new ValidationException("You must complete a reservation before reviewing");
        }

        if (reviewRepository.existsByCustomerIdAndRestaurantId(customer.getId(), restaurant.getId())) {
            throw new ValidationException("You have already reviewed this restaurant");
        }

        Review review = new Review();
        review.setCustomer(customer);
        review.setRestaurant(restaurant);
        review.setRating(request.rating());
        review.setComment(request.comment());
        review = reviewRepository.save(review);

        return new ReviewResponse(
                review.getId(),
                customer.getName(),
                restaurant.getName(),
                review.getRating(),
                review.getComment(),
                review.getCreatedAt());
    }

    public ReviewResponse getReviewById(Long id) {
        Review review = reviewRepository.findWithCustomerAndRestaurantById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Review not found"));
        return new ReviewResponse(
                review.getId(),
                review.getCustomer().getName(),
                review.getRestaurant().getName(),
                review.getRating(),
                review.getComment(),
                review.getCreatedAt());
    }

}