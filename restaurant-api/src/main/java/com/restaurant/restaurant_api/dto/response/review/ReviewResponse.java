package com.restaurant.restaurant_api.dto.response.review;

public class ReviewResponse {

    private Long id;
    private Integer rating;
    private String comment;
    private Long restaurantId;
    private Long customerId;

    // Constructor
    public ReviewResponse(Long id, Integer rating, String comment, Long restaurantId, Long customerId) {
        this.id = id;
        this.rating = rating;
        this.comment = comment;
        this.restaurantId = restaurantId;
        this.customerId = customerId;
    }

    // Getters and Setters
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

    public Long getRestaurantId() {
        return restaurantId;
    }

    public void setRestaurantId(Long restaurantId) {
        this.restaurantId = restaurantId;
    }

    public Long getCustomerId() {
        return customerId;
    }

    public void setCustomerId(Long customerId) {
        this.customerId = customerId;
    }
}
