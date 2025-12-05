package com.restaurant.reservation_api.dto.request;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record ReviewRequestWithoutRestaurantId(
        @NotNull(message = "Rating is required") 
        @Min(value = 1, message = "Rating must be at least 1") 
        @Max(value = 5, message = "Rating must be at most 5") 
        @Schema(description = "Rating from 1 to 5", example = "5")
        Integer rating,
        
        @Size(max = 1000, message = "Comment cannot exceed 1000 characters") 
        @Schema(description = "Review comment", example = "Excellent food and service!")
        String comment
) {}