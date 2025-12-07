package com.restaurant.service;

import com.restaurant.dto.CreateReviewRequest;
import com.restaurant.dto.ReviewResponse;
import com.restaurant.exception.ConflictException;
import com.restaurant.exception.ResourceNotFoundException;
import com.restaurant.exception.ValidationException;
import com.restaurant.model.Reservation;
import com.restaurant.model.ReservationStatus;
import com.restaurant.model.Review;
import com.restaurant.repository.ReservationRepository;
import com.restaurant.repository.ReviewRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Objects;

/**
 * Service for managing reviews with business rules enforcement.
 * Only COMPLETED reservations can have reviews.
 */
@Service
@Transactional
@SuppressWarnings({"DataFlowIssue", "null"})
public class ReviewService {

    private static final double DEFAULT_RATING = 0.0;

    private final ReviewRepository reviewRepository;
    private final ReservationRepository reservationRepository;

    public ReviewService(ReviewRepository reviewRepository,
                        ReservationRepository reservationRepository) {
        this.reviewRepository = reviewRepository;
        this.reservationRepository = reservationRepository;
    }

    public ReviewResponse createReview(CreateReviewRequest request) {
        Long reservationId = Objects.requireNonNull(request.getReservationId(), "Reservation ID is required");
        Reservation reservation = findReservation(reservationId);
        
        validateReservationStatus(reservation);
        validateReviewNotExists(reservationId);
        
        Review review = new Review(reservation, request.getRating(), request.getComment());
        Review saved = reviewRepository.save(review);
        return ReviewResponse.fromEntity(Objects.requireNonNull(saved));
    }

    public ReviewResponse getReview(Long id) {
        return ReviewResponse.fromEntity(findReview(id));
    }

    public List<ReviewResponse> getAllReviews() {
        return reviewRepository.findAll()
                .stream()
                .map(ReviewResponse::fromEntity)
                .toList();
    }

    public List<ReviewResponse> getReviewsByRestaurant(Long restaurantId) {
        Objects.requireNonNull(restaurantId, "Restaurant ID is required");
        return reviewRepository.findByRestaurantId(restaurantId)
                .stream()
                .map(ReviewResponse::fromEntity)
                .toList();
    }

    public List<ReviewResponse> getReviewsByCustomer(Long customerId) {
        Objects.requireNonNull(customerId, "Customer ID is required");
        return reviewRepository.findByCustomerId(customerId)
                .stream()
                .map(ReviewResponse::fromEntity)
                .toList();
    }

    public Double getAverageRatingByRestaurant(Long restaurantId) {
        Objects.requireNonNull(restaurantId, "Restaurant ID is required");
        Double average = reviewRepository.calculateAverageRatingByRestaurantId(restaurantId);
        return average != null ? average : DEFAULT_RATING;
    }

    private void validateReservationStatus(Reservation reservation) {
        if (reservation.getStatus() != ReservationStatus.COMPLETED) {
            throw new ValidationException("Only COMPLETED reservations can be reviewed");
        }
    }

    private void validateReviewNotExists(Long reservationId) {
        if (reviewRepository.existsByReservationId(reservationId)) {
            throw new ConflictException("This reservation already has a review");
        }
    }

    @SuppressWarnings("DataFlowIssue")
    private Reservation findReservation(Long id) {
        Objects.requireNonNull(id, "Reservation ID is required");
        Reservation reservation = reservationRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Reservation", id));
        return Objects.requireNonNull(reservation);
    }

    @SuppressWarnings("DataFlowIssue")
    private Review findReview(Long id) {
        Objects.requireNonNull(id, "Review ID is required");
        Review review = reviewRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Review", id));
        return Objects.requireNonNull(review);
    }
}

