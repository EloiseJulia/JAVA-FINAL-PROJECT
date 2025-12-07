package com.restaurant.restaurant_api.dto.response.review;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ReviewSummaryResponse {
    private Long id;
    private Integer rating;
    private String comment;
    private String customerName;
    private String restaurantName;
    private LocalDateTime createdAt;
}