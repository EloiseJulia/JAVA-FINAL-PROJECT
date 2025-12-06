package com.restaurant.reservation_api.service;

import com.restaurant.reservation_api.dto.request.CreateReviewRequest;
import com.restaurant.reservation_api.dto.response.ReviewResponse;
import com.restaurant.reservation_api.exception.ConflictException;
import com.restaurant.reservation_api.exception.ResourceNotFoundException;
import com.restaurant.reservation_api.model.*;
import com.restaurant.reservation_api.repository.ReservationRepository;
import com.restaurant.reservation_api.repository.ReviewRepository;
import com.restaurant.reservation_api.util.MessageConstants;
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

    public Review createReview(CreateReviewRequest request) {
        Reservation reservation = reservationRepository.findById(request.reservationId())
                .orElseThrow(() -> new ResourceNotFoundException(MessageConstants.RESERVATION_NOT_FOUND));

        if (reservation.getStatus() != ReservationStatus.COMPLETED) {
            throw new ConflictException(MessageConstants.REVIEW_ONLY_COMPLETED);
        }

        if (reviewRepository.existsByReservation_Id(reservation.getId())) {
            throw new ConflictException(MessageConstants.REVIEW_ALREADY_EXISTS);
        }

        Review review = new Review();
        review.setRating(request.rating());
        review.setComment(request.comment());
        review.setReservation(reservation);
        review.setRestaurant(reservation.getTable().getRestaurant());

        return reviewRepository.save(review);
    }

    @Transactional(readOnly = true)
    public List<ReviewResponse> getReviewsByRestaurant(Long restaurantId) {
        return reviewRepository.findByRestaurant_Id(restaurantId).stream()
                .map(ReviewResponse::fromEntity)
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public Double getAverageRating(Long restaurantId) {
        Double avg = reviewRepository.getAverageRatingByRestaurant(restaurantId);
        return avg != null ? avg : 0.0;
    }

    @Transactional(readOnly = true)
    public Map<Long, Double> getAllAverageRatings() {
        List<Object[]> results = reviewRepository.findAllAverageRatings();
        return results.stream()
                .collect(Collectors.toMap(
                        row -> ((Number) row[0]).longValue(),
                        row -> {
                            Object val = row[1];
                            if (val == null)
                                return 0.0;
                            return ((Number) val).doubleValue();
                        },
                        (v1, v2) -> v1));
    }
}