package com.restaurant.reservation_api.dto.response;

import com.restaurant.reservation_api.model.Customer;
import com.restaurant.reservation_api.model.Review;

public record ReviewResponse(
        Long id,
        Integer rating,
        String comment,
        String customerName,
        Long reservationId) {
    public static ReviewResponse fromEntity(Review review) {
        String customerName = "Unknown";
        if (review.getReservation() != null && review.getReservation().getCustomer() != null) {
            Customer c = review.getReservation().getCustomer();
            customerName = c.getFirstName() + " " + c.getLastName();
        }

        return new ReviewResponse(
                review.getId(),
                review.getRating(),
                review.getComment(),
                customerName,
                review.getReservation() != null ? review.getReservation().getId() : null);
    }
}