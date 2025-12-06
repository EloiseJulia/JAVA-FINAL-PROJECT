package com.restaurant.reservation_api.dto.response;

import com.restaurant.reservation_api.entity.Review;
import java.time.LocalDateTime;

public class ReviewResponse {
    private Long id;
    private Integer rating;
    private String comment;
    private String customerName;
    private LocalDateTime createdAt;

    public ReviewResponse(Review review) {
        this.id = review.getId();
        this.rating = review.getRating();
        this.comment = review.getComment();
        this.createdAt = review.getCreatedAt();
        this.customerName = extractCustomerName(review);
    }

    private String extractCustomerName(Review review) {
        if (review.getReservation() != null && 
            review.getReservation().getCustomer() != null) {
            var customer = review.getReservation().getCustomer();
            return customer.getFirstName() + " " + customer.getLastName();
        }
        return "Anonymous";
    }

    // --- Getters ---
    public Long getId() { return id; }
    public Integer getRating() { return rating; }
    public String getComment() { return comment; }
    public String getCustomerName() { return customerName; }
    public LocalDateTime getCreatedAt() { return createdAt; }
}