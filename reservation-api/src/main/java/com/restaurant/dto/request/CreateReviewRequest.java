package com.restaurant.dto.request;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public class CreateReviewRequest {

    @NotNull(message = "Reservation id is required")
    private Long reservationId;

    @Min(value = 1, message = "Rating must be at least 1")
    @Max(value = 5, message = "Rating must be at most 5")
    private int rating;

    @Size(max = 500, message = "Comment must be at most 500 characters")
    private String comment;

    public Long getReservationId() {
        return reservationId;
    }

    public int getRating() {
        return rating;
    }

    public String getComment() {
        return comment;
    }
}


