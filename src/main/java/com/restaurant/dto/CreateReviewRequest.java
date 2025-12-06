package com.restaurant.dto;

import lombok.Data;

@Data
public class CreateReviewRequest {
    private int rating;
    private String comment;
    private Long reservationId;
}