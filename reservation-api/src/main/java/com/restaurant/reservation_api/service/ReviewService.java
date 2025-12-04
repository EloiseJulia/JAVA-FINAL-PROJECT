package com.restaurant.reservation_api.service;

import com.restaurant.reservation_api.dto.request.CreateReviewRequest;
import com.restaurant.reservation_api.dto.response.RestaurantReviewsResponse;
import com.restaurant.reservation_api.dto.response.ReviewResponse;
import com.restaurant.reservation_api.exception.ConflictException;
import com.restaurant.reservation_api.exception.ResourceNotFoundException;
import com.restaurant.reservation_api.exception.ValidationException;
import com.restaurant.reservation_api.model.Reservation;
import com.restaurant.reservation_api.model.ReservationStatus;
import com.restaurant.reservation_api.model.Restaurant;
import com.restaurant.reservation_api.model.Review;
import com.restaurant.reservation_api.repository.ReservationRepository;
import com.restaurant.reservation_api.repository.RestaurantRepository;
import com.restaurant.reservation_api.repository.ReviewRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

/**
 * Service for managing restaurant reviews.
 */
@Service
@Transactional
public class ReviewService {

    private final ReviewRepository reviewRepository;
    private final ReservationRepository reservationRepository;
    private final RestaurantRepository restaurantRepository;

    public ReviewService(
        ReviewRepository reviewRepository,
        ReservationRepository reservationRepository,
        RestaurantRepository restaurantRepository
    ) {
        this.reviewRepository = reviewRepository;
        this.reservationRepository = reservationRepository;
        this.restaurantRepository = restaurantRepository;
    }

    public ReviewResponse createReview(Long reservationId, CreateReviewRequest request) {
        Reservation reservation = findReservationById(reservationId);
        validateReservationForReview(reservation);
        validateNoExistingReview(reservationId);

        Restaurant restaurant = reservation.getTable().getRestaurant();
        Review review = new Review(reservation, restaurant, request.rating(), request.comment());
        Review saved = reviewRepository.save(review);

        return mapToResponse(saved);
    }

    @Transactional(readOnly = true)
    public RestaurantReviewsResponse getReviewsByRestaurantId(Long restaurantId) {
        Restaurant restaurant = findRestaurantById(restaurantId);
        List<Review> reviews = reviewRepository.findByRestaurantIdOrderByCreatedAtDesc(restaurantId);
        Double averageRating = reviewRepository.calculateAverageRatingByRestaurantId(restaurantId);
        Long totalReviews = reviewRepository.countByRestaurantId(restaurantId);

        List<ReviewResponse> reviewResponses = reviews.stream()
            .map(this::mapToResponse)
            .collect(Collectors.toList());

        return new RestaurantReviewsResponse(
            restaurant.getId(),
            restaurant.getName(),
            averageRating != null ? Math.round(averageRating * 10.0) / 10.0 : 0.0,
            totalReviews,
            reviewResponses
        );
    }

    @Transactional(readOnly = true)
    public ReviewResponse getReviewById(Long reviewId) {
        Review review = reviewRepository.findById(reviewId)
            .orElseThrow(() -> new ResourceNotFoundException("Review not found with id: " + reviewId));
        return mapToResponse(review);
    }

    private Reservation findReservationById(Long id) {
        return reservationRepository.findById(id)
            .orElseThrow(() -> new ResourceNotFoundException("Reservation not found with id: " + id));
    }

    private Restaurant findRestaurantById(Long id) {
        return restaurantRepository.findById(id)
            .orElseThrow(() -> new ResourceNotFoundException("Restaurant not found with id: " + id));
    }

    private void validateReservationForReview(Reservation reservation) {
        if (reservation.getStatus() != ReservationStatus.COMPLETED) {
            throw new ValidationException("Only completed reservations can be reviewed");
        }
    }

    private void validateNoExistingReview(Long reservationId) {
        if (reviewRepository.existsByReservationId(reservationId)) {
            throw new ConflictException("A review already exists for this reservation");
        }
    }

    private ReviewResponse mapToResponse(Review review) {
        return new ReviewResponse(
            review.getId(),
            review.getReservation().getId(),
            review.getRestaurant().getId(),
            review.getRestaurant().getName(),
            review.getReservation().getCustomer().getName(),
            review.getRating(),
            review.getComment(),
            review.getCreatedAt()
        );
    }
}

