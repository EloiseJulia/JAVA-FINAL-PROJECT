// src/main/java/com/reservation/system/dto/review/ReviewResponseDTO.java

package com.restaurant.reservation.dto.review;

public class ReviewResponseDTO {

    private Long id;
    private Integer rating;
    private String comment;
    private Long reservationId;
    private Long restaurantId;

    // --- Getters and Setters ---
    // (请自行添加所有字段的 Getter 和 Setter)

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

    public Long getReservationId() {
        return reservationId;
    }

    public void setReservationId(Long reservationId) {
        this.reservationId = reservationId;
    }

    public Long getRestaurantId() {
        return restaurantId;
    }

    public void setRestaurantId(Long restaurantId) {
        this.restaurantId = restaurantId;
    }
}