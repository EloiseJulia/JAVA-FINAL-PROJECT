package com.restaurant.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

/**
 * DTO for creating a new review.
 */
@Schema(description = "Request to create a new review for a completed reservation")
public class CreateReviewRequest {

    @Schema(description = "Reservation ID", example = "1", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotNull(message = "Reservation ID is required")
    private Long reservationId;

    @Schema(description = "Rating (1-5 stars)", example = "5", requiredMode = Schema.RequiredMode.REQUIRED, minimum = "1", maximum = "5")
    @NotNull(message = "Rating is required")
    @Min(value = 1, message = "Rating must be at least 1")
    @Max(value = 5, message = "Rating must be at most 5")
    private Integer rating;

    @Schema(description = "Review comment", example = "Great food and excellent service!")
    @Size(max = 1000, message = "Comment must not exceed 1000 characters")
    private String comment;

    public CreateReviewRequest() {
    }

    public CreateReviewRequest(Long reservationId, Integer rating, String comment) {
        this.reservationId = reservationId;
        this.rating = rating;
        this.comment = comment;
    }

    public Long getReservationId() {
        return reservationId;
    }

    public void setReservationId(Long reservationId) {
        this.reservationId = reservationId;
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

