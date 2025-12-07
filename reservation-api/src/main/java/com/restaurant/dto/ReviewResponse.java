package com.restaurant.dto;

import com.restaurant.model.Review;
import io.swagger.v3.oas.annotations.media.Schema;
import java.time.LocalDateTime;

/**
 * DTO for review responses.
 * Includes related reservation, restaurant, and customer information.
 */
@Schema(description = "Review information with related reservation, restaurant, and customer details")
public class ReviewResponse {

    @Schema(description = "Review ID", example = "1")
    private Long id;

    @Schema(description = "Reservation ID", example = "1")
    private Long reservationId;

    @Schema(description = "Rating (1-5 stars)", example = "5")
    private Integer rating;

    @Schema(description = "Review comment", example = "Great food and excellent service!")
    private String comment;

    @Schema(description = "Review creation date and time", example = "2025-12-07T10:00:00")
    private LocalDateTime createdAt;

    @Schema(description = "Restaurant ID", example = "1")
    private Long restaurantId;

    @Schema(description = "Restaurant name", example = "Le Gourmet")
    private String restaurantName;

    @Schema(description = "Customer ID", example = "1")
    private Long customerId;

    @Schema(description = "Customer name", example = "John Doe")
    private String customerName;

    public ReviewResponse() {
    }

    /**
     * Creates a ReviewResponse from a Review entity.
     *
     * @param review the review entity
     * @return the review response DTO
     */
    public static ReviewResponse fromEntity(Review review) {
        ReviewResponse response = new ReviewResponse();
        response.setId(review.getId());
        response.setRating(review.getRating());
        response.setComment(review.getComment());
        response.setCreatedAt(review.getCreatedAt());

        if (review.getReservation() != null) {
            response.setReservationId(review.getReservation().getId());

            if (review.getReservation().getCustomer() != null) {
                response.setCustomerId(review.getReservation().getCustomer().getId());
                response.setCustomerName(review.getReservation().getCustomer().getName());
            }

            if (review.getReservation().getTable() != null &&
                review.getReservation().getTable().getRestaurant() != null) {
                var restaurant = review.getReservation().getTable().getRestaurant();
                response.setRestaurantId(restaurant.getId());
                response.setRestaurantName(restaurant.getName());
            }
        }

        return response;
    }

    // Getters and Setters
    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Long getReservationId() {
        return reservationId;
    }

    public void setReservationId(Long reservationId) {
        this.reservationId = reservationId;
    }

    public Integer getRating() {
        return rating;
    }

    public void setRating(Integer rating) {
        this.rating = rating;
    }

    public String getComment() {
        return comment;
    }

    public void setComment(String comment) {
        this.comment = comment;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }

    public Long getRestaurantId() {
        return restaurantId;
    }

    public void setRestaurantId(Long restaurantId) {
        this.restaurantId = restaurantId;
    }

    public String getRestaurantName() {
        return restaurantName;
    }

    public void setRestaurantName(String restaurantName) {
        this.restaurantName = restaurantName;
    }

    public Long getCustomerId() {
        return customerId;
    }

    public void setCustomerId(Long customerId) {
        this.customerId = customerId;
    }

    public String getCustomerName() {
        return customerName;
    }

    public void setCustomerName(String customerName) {
        this.customerName = customerName;
    }
}

