package com.restaurant.reservation.mapper;

import com.restaurant.reservation.dto.request.CreateReviewRequest;
import com.restaurant.reservation.dto.response.ReviewResponse;
import com.restaurant.reservation.model.Customer;
import com.restaurant.reservation.model.Reservation;
import com.restaurant.reservation.model.Restaurant;
import com.restaurant.reservation.model.Review;

public final class ReviewMapper {

    private ReviewMapper() {
    }

    public static ReviewResponse toResponse(Review review) {
        return new ReviewResponse(
            review.getId(),
            review.getRating(),
            review.getComment(),
            review.getCreatedAt(),
            review.getCustomer() != null ? review.getCustomer().getId() : null,
            review.getRestaurant() != null ? review.getRestaurant().getId() : null,
            review.getReservation() != null ? review.getReservation().getId() : null
        );
    }

    public static Review fromRequest(CreateReviewRequest request,
                                     Customer customer,
                                     Restaurant restaurant,
                                     Reservation reservation) {
        Review review = new Review();
        review.setRating(request.getRating());
        review.setComment(request.getComment());
        review.setCustomer(customer);
        review.setRestaurant(restaurant);
        review.setReservation(reservation);
        return review;
    }
}
