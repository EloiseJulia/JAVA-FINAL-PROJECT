package com.restaurant.reservation.service;

import com.restaurant.reservation.dto.request.CreateReviewRequest;
import com.restaurant.reservation.dto.response.ReviewResponse;
import com.restaurant.reservation.exception.ConflictException;
import com.restaurant.reservation.exception.ResourceNotFoundException;
import com.restaurant.reservation.model.Reservation;
import com.restaurant.reservation.model.ReservationStatus;
import com.restaurant.reservation.model.Review;
import com.restaurant.reservation.repository.ReservationRepository;
import com.restaurant.reservation.repository.ReviewRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class ReviewService {

    private final ReviewRepository reviewRepository;
    private final ReservationRepository reservationRepository;

    public ReviewService(ReviewRepository reviewRepository, ReservationRepository reservationRepository) {
        this.reviewRepository = reviewRepository;
        this.reservationRepository = reservationRepository;
    }

    @Transactional
    public ReviewResponse createReview(CreateReviewRequest request) {
        Reservation reservation = reservationRepository.findById(request.getReservationId())
                .orElseThrow(() -> new ResourceNotFoundException("Reservation not found"));

        // Rule: Only CONFIRMED reservations can be reviewed
        // (In a real system, we would also check if the date is in the past, 
        // but for simplicity/testing, we just check status)
        if (reservation.getStatus() != ReservationStatus.CONFIRMED) {
            throw new ConflictException("Only confirmed reservations can be reviewed");
        }

        // Rule: One review per reservation
        // We enforce this with unique constraint on Review.reservation_id, 
        // but we can also check here to give better error message (optional, DataIntegrityViolationException will be thrown anyway)

        Review review = new Review(
                request.getRating(),
                request.getComment(),
                reservation
        );

        Review savedReview = reviewRepository.save(review);
        return mapToResponse(savedReview);
    }

    @Transactional(readOnly = true)
    public List<ReviewResponse> getRestaurantReviews(Long restaurantId) {
        return reviewRepository.findByRestaurantId(restaurantId).stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    private ReviewResponse mapToResponse(Review review) {
        ReviewResponse response = new ReviewResponse();
        response.setId(review.getId());
        response.setRating(review.getRating());
        response.setComment(review.getComment());
        response.setCreatedAt(review.getCreatedAt());
        response.setCustomerName(review.getReservation().getCustomer().getFirstName());
        return response;
    }
}

