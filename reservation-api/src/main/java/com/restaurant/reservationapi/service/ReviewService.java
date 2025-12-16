package com.restaurant.reservationapi.service;

import com.restaurant.reservationapi.dto.request.ReviewRequestDTO;
import com.restaurant.reservationapi.dto.response.ReviewResponseDTO;
import com.restaurant.reservationapi.exception.BusinessException;
import com.restaurant.reservationapi.exception.DuplicateResourceException;
import com.restaurant.reservationapi.exception.ForbiddenException;
import com.restaurant.reservationapi.exception.ResourceNotFoundException;
import com.restaurant.reservationapi.model.Reservation;
import com.restaurant.reservationapi.model.ReservationStatus;
import com.restaurant.reservationapi.model.Review;
import com.restaurant.reservationapi.repository.ReservationRepository;
import com.restaurant.reservationapi.repository.RestaurantRepository;
import com.restaurant.reservationapi.repository.ReviewRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class ReviewService {

    private final ReviewRepository reviewRepository;
    private final ReservationRepository reservationRepository;
    private final RestaurantRepository restaurantRepository;

    @Transactional
    public ReviewResponseDTO createReview(ReviewRequestDTO request, String customerEmail) {
        Reservation reservation = reservationRepository.findById(request.reservationId())
                .orElseThrow(() -> new ResourceNotFoundException("Reservation not found with id: " + request.reservationId()));

        if (reservation.getCustomer() == null
                || reservation.getCustomer().getEmail() == null
                || !reservation.getCustomer().getEmail().equalsIgnoreCase(customerEmail)) {
            throw new ForbiddenException("You can only review your own reservations");
        }

        if (reservation.getStatus() != ReservationStatus.COMPLETED) {
            throw new BusinessException("Only completed reservations can be reviewed");
        }

        reviewRepository.findByReservationId(request.reservationId()).ifPresent(existing -> {
            throw new DuplicateResourceException("Review already exists for this reservation");
        });

        Review review = Review.builder()
                .reservation(reservation)
                .restaurant(reservation.getTable().getRestaurant())
                .rating(request.rating())
                .comment(request.comment())
                .build();

        Review saved = reviewRepository.save(review);
        return toResponse(saved);
    }

    @Transactional(readOnly = true)
    public List<ReviewResponseDTO> getReviewsByRestaurant(Long restaurantId) {
        restaurantRepository.findById(restaurantId)
                .orElseThrow(() -> new ResourceNotFoundException("Restaurant not found with id: " + restaurantId));

        return reviewRepository.findAllByRestaurantIdOrderByCreatedAtDesc(restaurantId).stream()
                .map(this::toResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public Double getAverageRating(Long restaurantId) {
        restaurantRepository.findById(restaurantId)
                .orElseThrow(() -> new ResourceNotFoundException("Restaurant not found with id: " + restaurantId));

        Double average = reviewRepository.calculateAverageRatingByRestaurantId(restaurantId);
        return average != null ? average : 0.0;
    }

    private ReviewResponseDTO toResponse(Review review) {
        return new ReviewResponseDTO(
                review.getId(),
                review.getReservation().getId(),
                review.getRestaurant().getId(),
                review.getRating(),
                review.getComment(),
                review.getCreatedAt());
    }
}

