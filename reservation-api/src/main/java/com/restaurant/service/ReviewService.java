package com.restaurant.service;

import com.restaurant.entity.Reservation;
import com.restaurant.entity.Restaurant;
import com.restaurant.entity.Review;
import com.restaurant.enums.ReservationStatus;
import com.restaurant.exception.ConflictException;
import com.restaurant.exception.ResourceNotFoundException;
import com.restaurant.repository.ReservationRepository;
import com.restaurant.repository.RestaurantRepository;
import com.restaurant.repository.ReviewRepository;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

@Service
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

    public Review createReview(Long restaurantId, Long reservationId, int rating, String comment) {
        Reservation reservation = loadReservation(reservationId);
        ensureCompletedReservation(reservation);
        Restaurant restaurant = loadRestaurant(restaurantId);
        ensureReservationMatchesRestaurant(reservation, restaurant);
        ensureNoExistingReview(reservation);
        Review review = buildReview(reservation, restaurant, rating, comment);
        Review saved = reviewRepository.save(review);
        updateAverageRating(restaurant);
        return saved;
    }

    public List<Review> getReviewsForRestaurant(Long restaurantId) {
        loadRestaurant(restaurantId);
        return reviewRepository.findByRestaurantId(restaurantId);
    }

    private void ensureCompletedReservation(Reservation reservation) {
        if (reservation.getStatus() != ReservationStatus.COMPLETED) {
            throw new ConflictException("Only completed reservations can be reviewed");
        }
    }

    private void ensureReservationMatchesRestaurant(Reservation reservation, Restaurant restaurant) {
        if (!reservation.getRestaurant().getId().equals(restaurant.getId())) {
            throw new ConflictException("Reservation does not belong to restaurant");
        }
    }

    private void ensureNoExistingReview(Reservation reservation) {
        reviewRepository
                .findByReservation(reservation)
                .ifPresent(existing -> {
                    throw new ConflictException("Reservation already has a review");
                });
    }

    private Review buildReview(
            Reservation reservation,
            Restaurant restaurant,
            int rating,
            String comment
    ) {
        Review review = new Review();
        review.setReservation(reservation);
        review.setRestaurant(restaurant);
        review.setRating(rating);
        review.setComment(comment);
        review.setCreatedAt(LocalDateTime.now());
        return review;
    }

    private void updateAverageRating(Restaurant restaurant) {
        List<Review> reviews = reviewRepository.findByRestaurantId(restaurant.getId());
        double average = reviews
                .stream()
                .mapToInt(Review::getRating)
                .average()
                .orElse(0.0);
        restaurant.setAverageRating(average);
        restaurantRepository.save(restaurant);
    }

    private Reservation loadReservation(Long id) {
        return reservationRepository
                .findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Reservation not found"));
    }

    private Restaurant loadRestaurant(Long id) {
        return restaurantRepository
                .findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Restaurant not found"));
    }
}

