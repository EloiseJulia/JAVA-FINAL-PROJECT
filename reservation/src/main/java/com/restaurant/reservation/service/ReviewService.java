package com.restaurant.reservation.service;

import com.restaurant.reservation.dto.request.CreateReviewRequest;
import com.restaurant.reservation.dto.response.ReviewResponse;
import com.restaurant.reservation.exception.BadRequestException;
import com.restaurant.reservation.exception.BusinessConflictException;
import com.restaurant.reservation.exception.ForbiddenException;
import com.restaurant.reservation.exception.ResourceNotFoundException;
import com.restaurant.reservation.mapper.ReviewMapper;
import com.restaurant.reservation.model.Reservation;
import com.restaurant.reservation.model.ReservationStatus;
import com.restaurant.reservation.model.Review;
import com.restaurant.reservation.repository.ReservationRepository;
import com.restaurant.reservation.repository.ReviewRepository;
import java.util.List;
import java.util.stream.Collectors;
import org.springframework.stereotype.Service;

@Service
public class ReviewService {

    private final ReviewRepository reviewRepository;
    private final ReservationRepository reservationRepository;

    public ReviewService(ReviewRepository reviewRepository,
                         ReservationRepository reservationRepository) {
        this.reviewRepository = reviewRepository;
        this.reservationRepository = reservationRepository;
    }

    public ReviewResponse createReview(Long customerId, CreateReviewRequest request) {
        Reservation reservation = reservationRepository.findById(request.getReservationId())
            .orElseThrow(() -> new ResourceNotFoundException("Reservation not found"));
        if (reviewRepository.existsByReservationId(request.getReservationId())) {
            throw new BusinessConflictException("Reservation already has a review");
        }
        if (reservation.getStatus() != ReservationStatus.COMPLETED) {
            throw new BusinessConflictException("Only completed reservations can be reviewed");
        }
        if (reservation.getCustomer() == null || !reservation.getCustomer().getId().equals(customerId)) {
            throw new ForbiddenException("Review not allowed for this reservation");
        }
        if (reservation.getRestaurantTable() == null
            || reservation.getRestaurantTable().getRestaurant() == null) {
            throw new BadRequestException("Table missing restaurant");
        }
        Review review = ReviewMapper.fromRequest(
            request,
            reservation.getCustomer(),
            reservation.getRestaurantTable().getRestaurant(),
            reservation
        );
        Review saved = reviewRepository.save(review);
        return ReviewMapper.toResponse(saved);
    }

    public List<ReviewResponse> listByRestaurant(Long restaurantId) {
        return reviewRepository.findByRestaurantId(restaurantId)
            .stream()
            .map(ReviewMapper::toResponse)
            .collect(Collectors.toList());
    }

    public List<ReviewResponse> listByCustomer(Long customerId) {
        return reviewRepository.findByCustomerId(customerId)
            .stream()
            .map(ReviewMapper::toResponse)
            .collect(Collectors.toList());
    }

    public List<ReviewResponse> listReviews(Long restaurantId, Long customerId, Long reservationId) {
        return reviewRepository.findByFilters(restaurantId, customerId, reservationId).stream()
            .map(ReviewMapper::toResponse)
            .collect(Collectors.toList());
    }
}
