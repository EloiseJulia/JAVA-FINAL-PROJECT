package com.restaurant.restaurant_api.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record CreateReviewRequest(
                @NotNull(message = "Customer ID is required") Long customerId,
                @NotNull(message = "Restaurant ID is required") Long restaurantId,

                @Min(value = 1, message = "Rating must be between 1 and 5") @Max(value = 5, message = "Rating must be between 1 and 5") int rating,

                @NotBlank(message = "Comment is required") String comment) {
}