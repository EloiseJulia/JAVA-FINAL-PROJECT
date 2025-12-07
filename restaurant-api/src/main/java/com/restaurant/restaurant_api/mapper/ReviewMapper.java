package com.restaurant.restaurant_api.mapper;

import com.restaurant.restaurant_api.dto.request.review.CreateReviewRequest;
import com.restaurant.restaurant_api.dto.request.review.UpdateReviewRequest;
import com.restaurant.restaurant_api.dto.response.review.ReviewResponse;
import com.restaurant.restaurant_api.dto.response.review.ReviewSummaryResponse;
import com.restaurant.restaurant_api.model.entity.Customer;
import com.restaurant.restaurant_api.model.entity.Restaurant;
import com.restaurant.restaurant_api.model.entity.Review;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;

@Component
public class ReviewMapper {

    /**
     * Convert CreateReviewRequest to Review entity
     * Note: customer and restaurant need to be set separately in Service
     */
    public Review toEntity(CreateReviewRequest request) {
        if (request == null) {
            return null;
        }

        Review review = new Review();
        review.setRating(request.getRating());
        review.setComment(request.getComment());
        review.setCreatedAt(LocalDateTime.now());
        return review;
    }

    /**
     * Convert Review entity to ReviewResponse
     */
    public ReviewResponse toResponse(Review review) {
        if (review == null) {
            return null;
        }

        // Build customer info
        Long customerId = null;
        String customerName = null;
        if (review.getCustomer() != null) {
            customerId = review.getCustomer().getId();
            customerName = review.getCustomer().getFirstName() + " " +
                    review.getCustomer().getLastName();
        }

        // Build restaurant info
        Long restaurantId = null;
        String restaurantName = null;
        if (review.getRestaurant() != null) {
            restaurantId = review.getRestaurant().getId();
            restaurantName = review.getRestaurant().getName();
        }

        return ReviewResponse.builder()
                .id(review.getId())
                .rating(review.getRating())
                .comment(review.getComment())
                .customerId(customerId)
                .customerName(customerName)
                .restaurantId(restaurantId)
                .restaurantName(restaurantName)
                .createdAt(review.getCreatedAt())
                .updatedAt(review.getUpdatedAt())
                .build();
    }

    /**
     * Convert Review entity to ReviewSummaryResponse
     */
    public ReviewSummaryResponse toSummaryResponse(Review review) {
        if (review == null) {
            return null;
        }

        // Build customer info
        String customerName = null;
        if (review.getCustomer() != null) {
            customerName = review.getCustomer().getFirstName();
        }

        // Build restaurant info
        String restaurantName = null;
        if (review.getRestaurant() != null) {
            restaurantName = review.getRestaurant().getName();
        }

        return ReviewSummaryResponse.builder()
                .id(review.getId())
                .rating(review.getRating())
                .comment(review.getComment())
                .customerName(customerName)
                .restaurantName(restaurantName)
                .createdAt(review.getCreatedAt())
                .build();
    }

    /**
     * Create Review entity from components (used in Service)
     */
    public Review toEntity(Customer customer, Restaurant restaurant, CreateReviewRequest request) {
        Review review = toEntity(request);
        review.setCustomer(customer);
        review.setRestaurant(restaurant);
        return review;
    }

    /**
     * Update existing Review entity with UpdateReviewRequest data
     */
    public void updateEntityFromRequest(Review existingReview, UpdateReviewRequest request) {
        if (existingReview == null || request == null) {
            return;
        }

        if (request.getRating() != null) {
            existingReview.setRating(request.getRating());
        }
        if (request.getComment() != null) {
            existingReview.setComment(request.getComment());
        }

        existingReview.setUpdatedAt(LocalDateTime.now());
    }
}