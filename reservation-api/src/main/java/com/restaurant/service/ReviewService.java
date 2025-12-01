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
        if (reservation.getStatus() != ReservationStatus.COMPLETED) {
            throw new ConflictException("Only completed reservations can be reviewed");
        }
        Restaurant restaurant = loadRestaurant(restaurantId);
        if (!reservation.getRestaurant().getId().equals(restaurant.getId())) {
            throw new ConflictException("Reservation does not belong to restaurant");
        }
        if (reviewRepository.existsById(reservationId)) {
            throw new ConflictException("Reservation already has a review");
        }
        Review review = new Review();
        review.setReservation(reservation);
        review.setRestaurant(restaurant);
        review.setRating(rating);
        review.setComment(comment);
        review.setCreatedAt(LocalDateTime.now());
        return reviewRepository.save(review);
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



