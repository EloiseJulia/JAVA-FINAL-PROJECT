package com.restaurant.reservation_api.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class ReviewRequestDTO {
    @NotNull
    private Long restaurantId;

    @Min(1)
    @Max(5)
    private int rating;

    private String comment;
}