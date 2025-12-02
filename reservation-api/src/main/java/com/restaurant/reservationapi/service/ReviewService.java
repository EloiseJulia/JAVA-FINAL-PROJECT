package com.restaurant.reservationapi.service;

import com.restaurant.reservationapi.dto.request.CreateReviewRequest;
import com.restaurant.reservationapi.dto.response.ReviewResponse;
import com.restaurant.reservationapi.exception.ConflictException;
import com.restaurant.reservationapi.exception.ResourceNotFoundException;
import com.restaurant.reservationapi.exception.ValidationException;
import com.restaurant.reservationapi.model.*;
import com.restaurant.reservationapi.repository.ReviewRepository;
import com.restaurant.reservationapi.repository.ReservationRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class ReviewService {

    private final ReviewRepository reviewRepository;
    private final ReservationRepository reservationRepository;

    @Transactional
    public ReviewResponse createReview(CreateReviewRequest request) {
        // Find reservation
        Reservation reservation = reservationRepository.findById(request.getReservationId())
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Reservation not found with id: " + request.getReservationId()));

        // Validate reservation is completed
        if (reservation.getStatus() != ReservationStatus.COMPLETED) {
            throw new ValidationException(
                    "Only completed reservations can be reviewed. Current status: " + 
                    reservation.getStatus());
        }

        // Check if review already exists for this reservation
        if (reviewRepository.existsByReservationId(request.getReservationId())) {
            throw new ConflictException(
                    "A review already exists for this reservation");
        }

        // Create review
        Review review = new Review();
        review.setReservation(reservation);
        review.setRestaurant(reservation.getTable().getRestaurant());
        review.setCustomer(reservation.getCustomer());
        review.setRating(request.getRating());
        review.setComment(request.getComment());

        Review saved = reviewRepository.save(review);
        return mapToResponse(saved);
    }

    @Transactional(readOnly = true)
    public ReviewResponse getReviewById(Long id) {
        Review review = findReviewOrThrow(id);
        return mapToResponse(review);
    }

    @Transactional(readOnly = true)
    public List<ReviewResponse> getRestaurantReviews(Long restaurantId) {
        return reviewRepository.findByRestaurantId(restaurantId)
                .stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public List<ReviewResponse> getCustomerReviews(Long customerId) {
        return reviewRepository.findByCustomerId(customerId)
                .stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    private Review findReviewOrThrow(Long id) {
        return reviewRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Review not found with id: " + id));
    }

    private ReviewResponse mapToResponse(Review review) {
        return new ReviewResponse(
                review.getId(),
                review.getRestaurant().getId(),
                review.getRestaurant().getName(),
                review.getCustomer().getId(),
                review.getCustomer().getFirstName() + " " + 
                        review.getCustomer().getLastName(),
                review.getReservation().getId(),
                review.getRating(),
                review.getComment(),
                review.getCreatedAt()
        );
    }
}
