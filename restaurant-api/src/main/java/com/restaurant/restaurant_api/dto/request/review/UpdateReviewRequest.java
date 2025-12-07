package com.restaurant.restaurant_api.dto.request.review;

import jakarta.validation.constraints.NotNull;

public class UpdateReviewRequest {

    @NotNull(message = "Review ID cannot be null")
    private Long id;

    @NotNull(message = "Rating cannot be null")
    private Integer rating;

    private String comment;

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
}
