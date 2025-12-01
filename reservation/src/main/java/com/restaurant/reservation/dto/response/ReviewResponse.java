package com.restaurant.reservation.dto.response;

import java.time.LocalDateTime;

public class ReviewResponse {
    private Long id;
    private int rating;
    private String comment;
    private LocalDateTime createdAt;
    private Long customerId;
    private Long restaurantId;
    private Long reservationId;

    public ReviewResponse(Long id,
                          int rating,
                          String comment,
                          LocalDateTime createdAt,
                          Long customerId,
                          Long restaurantId,
                          Long reservationId) {
        this.id = id;
        this.rating = rating;
        this.comment = comment;
        this.createdAt = createdAt;
        this.customerId = customerId;
        this.restaurantId = restaurantId;
        this.reservationId = reservationId;
    }

    public Long getId() {
        return id;
    }

    public int getRating() {
        return rating;
    }

    public String getComment() {
        return comment;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public Long getCustomerId() {
        return customerId;
    }

    public Long getRestaurantId() {
        return restaurantId;
    }

    public Long getReservationId() {
        return reservationId;
    }
}
