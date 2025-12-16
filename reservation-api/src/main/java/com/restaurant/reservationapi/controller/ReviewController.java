package com.restaurant.reservationapi.controller;

import com.restaurant.reservationapi.dto.request.ReviewRequestDTO;
import com.restaurant.reservationapi.dto.response.ReviewResponseDTO;
import com.restaurant.reservationapi.service.ReviewService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@Tag(name = "Reviews", description = "Review management APIs")
@RestController
@RequestMapping("/api/reviews")
@RequiredArgsConstructor
public class ReviewController {

    private final ReviewService reviewService;

    @Operation(
            summary = "Create a review",
            description = "Create a review for a completed reservation. Only reservations with COMPLETED status can be reviewed."
    )
    @ApiResponses(value = {
            @ApiResponse(responseCode = "201", description = "Review created successfully"),
            @ApiResponse(responseCode = "400", description = "Validation error"),
            @ApiResponse(responseCode = "404", description = "Reservation not found"),
            @ApiResponse(responseCode = "409", description = "Business rule violation (reservation not completed or review already exists)")
    })
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @PreAuthorize("hasRole('CUSTOMER')")
    public ReviewResponseDTO createReview(
            @Valid @RequestBody ReviewRequestDTO request,
            @AuthenticationPrincipal UserDetails userDetails) {
        return reviewService.createReview(request, userDetails.getUsername());
    }

    @Operation(
            summary = "Get reviews by restaurant",
            description = "Retrieve all reviews for a specific restaurant, ordered by creation date (newest first)"
    )
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Reviews retrieved successfully"),
            @ApiResponse(responseCode = "404", description = "Restaurant not found")
    })
    @GetMapping("/restaurant/{restaurantId}")
    public List<ReviewResponseDTO> getReviewsByRestaurant(
            @Parameter(description = "Restaurant ID", required = true, example = "1")
            @PathVariable Long restaurantId) {
        return reviewService.getReviewsByRestaurant(restaurantId);
    }

    @Operation(
            summary = "Get average rating for restaurant",
            description = "Calculate and return the average rating for a restaurant based on all reviews"
    )
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Average rating calculated"),
            @ApiResponse(responseCode = "404", description = "Restaurant not found")
    })
    @GetMapping("/restaurant/{restaurantId}/average-rating")
    public Double getAverageRating(
            @Parameter(description = "Restaurant ID", required = true, example = "1")
            @PathVariable Long restaurantId) {
        return reviewService.getAverageRating(restaurantId);
    }
}

