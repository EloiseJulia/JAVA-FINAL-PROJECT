package com.restaurant.reservationapi.dto.response;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class ReviewResponse {
    private Long id;
    private Long restaurantId;
    private String restaurantName;
    private Long customerId;
    private String customerName;
    private Long reservationId;
    private Integer rating;
    private String comment;
    private LocalDateTime createdAt;
}
