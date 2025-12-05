package com.restaurant.reservation_api.service;

import com.restaurant.reservation_api.dto.request.CreateReviewRequest;
import com.restaurant.reservation_api.exception.ConflictException;
import com.restaurant.reservation_api.exception.ResourceNotFoundException;
import com.restaurant.reservation_api.model.*;
import com.restaurant.reservation_api.repository.ReservationRepository;
import com.restaurant.reservation_api.repository.ReviewRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
@Transactional
public class ReviewService {
    private final ReviewRepository reviewRepository;
    private final ReservationRepository reservationRepository;

    public ReviewService(ReviewRepository rv, ReservationRepository rs) {
        this.reviewRepository = rv;
        this.reservationRepository = rs;
    }

    public void createReview(CreateReviewRequest request) {
        Reservation reservation = reservationRepository.findById(request.reservationId())
                .orElseThrow(() -> new ResourceNotFoundException("Reservation not found"));

        if (reservation.getStatus() != ReservationStatus.COMPLETED) {
            throw new ConflictException("Only completed reservations can be reviewed");
        }

        Review review = new Review();
        review.setRating(request.rating());
        review.setComment(request.comment());
        review.setReservation(reservation);
        review.setRestaurant(reservation.getTable().getRestaurant());
        reviewRepository.save(review);
    }

    @Transactional(readOnly = true)
    public Double getAverageRating(Long restaurantId) {
        return reviewRepository.getAverageRatingByRestaurant(restaurantId);
    }

    @Transactional(readOnly = true)
    public Map<Long, Double> getAllAverageRatings() {
        List<Object[]> results = reviewRepository.findAllAverageRatings();
        return results.stream()
                .collect(Collectors.toMap(
                        row -> (Long) row[0],
                        row -> (Double) row[1]));
    }
}