package com.restaurant.service;

import com.restaurant.dto.ReviewListResponse;
import com.restaurant.dto.ReviewRequest;
import com.restaurant.dto.ReviewResponse;
import com.restaurant.entity.Reservation;
import com.restaurant.entity.ReservationStatus;
import com.restaurant.entity.Restaurant;
import com.restaurant.entity.Review;
import com.restaurant.exception.ConflictException;
import com.restaurant.exception.ResourceNotFoundException;
import com.restaurant.repository.ReservationRepository;
import com.restaurant.repository.RestaurantRepository;
import com.restaurant.repository.ReviewRepository;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class ReviewService {

    private final ReviewRepository reviewRepository;
    private final ReservationRepository reservationRepository;
    private final RestaurantRepository restaurantRepository;

    public ReviewService(ReviewRepository reviewRepository,
                         ReservationRepository reservationRepository,
                         RestaurantRepository restaurantRepository) {
        this.reviewRepository = reviewRepository;
        this.reservationRepository = reservationRepository;
        this.restaurantRepository = restaurantRepository;
    }

    @Transactional
    public ReviewResponse createReview(ReviewRequest request) {
        Reservation reservation = reservationRepository.findById(request.reservationId())
                .orElseThrow(() -> new ResourceNotFoundException("Reservation not found"));
        ensureReservationOwner(reservation);
        if (reservation.getStatus() != ReservationStatus.COMPLETED) {
            throw new ConflictException("Only completed reservations can be reviewed");
        }
        if (reviewRepository.existsByReservationId(reservation.getId())) {
            throw new ConflictException("Reservation already reviewed");
        }
        Restaurant restaurant = reservation.getTable().getRestaurant();

        Review review = new Review();
        review.setRating(request.rating());
        review.setComment(request.comment());
        review.setReservation(reservation);
        review.setRestaurant(restaurant);

        Review saved = reviewRepository.save(review);
        return mapToResponse(saved);
    }

    public ReviewListResponse getReviewsForRestaurant(Long restaurantId) {
        if (!restaurantRepository.existsById(restaurantId)) {
            throw new ResourceNotFoundException("Restaurant not found with id: " + restaurantId);
        }
        List<ReviewResponse> responses = reviewRepository.findByRestaurantId(restaurantId).stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());

        double average = responses.isEmpty() ? 0.0 : responses.stream()
                .mapToInt(ReviewResponse::rating)
                .average()
                .orElse(0.0);

        return new ReviewListResponse(restaurantId, average, responses);
    }

    private void ensureReservationOwner(Reservation reservation) {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication == null || authentication.getName() == null) {
            throw new ConflictException("Missing authentication context for review");
        }
        String userEmail = authentication.getName();
        String customerEmail = reservation.getCustomer().getEmail();
        if (!userEmail.equalsIgnoreCase(customerEmail)) {
            throw new ConflictException("Only the reservation customer can submit a review");
        }
    }

    private ReviewResponse mapToResponse(Review review) {
        return new ReviewResponse(
                review.getId(),
                review.getRestaurant().getId(),
                review.getReservation().getId(),
                review.getReservation().getCustomer().getId(),
                review.getRating(),
                review.getComment()
        );
    }
}
