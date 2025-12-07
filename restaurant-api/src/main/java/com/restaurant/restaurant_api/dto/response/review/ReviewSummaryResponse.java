package com.restaurant.restaurant_api.dto.response.review;

import java.time.LocalDateTime;

public class ReviewSummaryResponse {
    private Long id;
    private Integer rating;
    private String comment;
    private String customerName;
    private String restaurantName;
    private LocalDateTime createdAt;

    public ReviewSummaryResponse() {
    }

    public ReviewSummaryResponse(Long id, Integer rating, String comment, String customerName,
            String restaurantName, LocalDateTime createdAt) {
        this.id = id;
        this.rating = rating;
        this.comment = comment;
        this.customerName = customerName;
        this.restaurantName = restaurantName;
        this.createdAt = createdAt;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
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

    public String getCustomerName() {
        return customerName;
    }

    public void setCustomerName(String customerName) {
        this.customerName = customerName;
    }

    public String getRestaurantName() {
        return restaurantName;
    }

    public void setRestaurantName(String restaurantName) {
        this.restaurantName = restaurantName;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }

    // Builder class
    public static class Builder {
        private Long id;
        private Integer rating;
        private String comment;
        private String customerName;
        private String restaurantName;
        private LocalDateTime createdAt;

        public Builder id(Long id) {
            this.id = id;
            return this;
        }

        public Builder rating(Integer rating) {
            this.rating = rating;
            return this;
        }

        public Builder comment(String comment) {
            this.comment = comment;
            return this;
        }

        public Builder customerName(String customerName) {
            this.customerName = customerName;
            return this;
        }

        public Builder restaurantName(String restaurantName) {
            this.restaurantName = restaurantName;
            return this;
        }

        public Builder createdAt(LocalDateTime createdAt) {
            this.createdAt = createdAt;
            return this;
        }

        public ReviewSummaryResponse build() {
            return new ReviewSummaryResponse(id, rating, comment, customerName, restaurantName, createdAt);
        }
    }

    public static Builder builder() {
        return new Builder();
    }
}