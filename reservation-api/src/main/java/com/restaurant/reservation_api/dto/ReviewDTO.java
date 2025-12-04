package com.restaurant.reservation_api.dto;

import lombok.Value;

@Value
public class ReviewDTO {
    Long id;
    Long customerId;
    Long restaurantId;
    int rating;
    String comment;
}