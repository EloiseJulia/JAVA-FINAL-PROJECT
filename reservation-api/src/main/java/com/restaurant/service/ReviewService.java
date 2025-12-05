package com.restaurant.service;

import com.restaurant.dto.request.CreateReviewRequest;
import com.restaurant.dto.response.ReviewResponse;
import com.restaurant.exception.BadRequestException;
import com.restaurant.exception.ConflictException;
import com.restaurant.model.Reservation;
import com.restaurant.model.ReservationStatus;
import com.restaurant.model.Review;
import com.restaurant.repository.ReviewRepository;
import java.time.LocalDateTime;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class ReviewService {

    private final ReviewRepository reviewRepository;
    private final ReservationService reservationService;
    private final RestaurantService restaurantService;

    public ReviewService(ReviewRepository reviewRepository,
                         ReservationService reservationService,
                         RestaurantService restaurantService) {
        this.reviewRepository = reviewRepository;
        this.reservationService = reservationService;
        this.restaurantService = restaurantService;
    }

    @Transactional
    public ReviewResponse createReview(Long reservationId, CreateReviewRequest request) {
        if (reviewRepository.existsByReservationId(reservationId)) {
            throw new ConflictException("Review already exists for this reservation");
        }
        Reservation reservation = reservationService.getReservationEntity(reservationId);
        if (reservation.getStatus() != ReservationStatus.COMPLETED) {
            throw new BadRequestException("Only completed reservations can be reviewed");
        }
        Review review = new Review(
                reservation.getTable().getRestaurant(),
                reservation,
                reservation.getCustomer(),
                request.rating(),
                request.comment(),
                LocalDateTime.now()
        );
        return toResponse(reviewRepository.save(review));
    }

    @Transactional(readOnly = true)
    public List<ReviewResponse> getReviewsForRestaurant(Long restaurantId) {
        restaurantService.getRestaurantEntity(restaurantId);
        return reviewRepository.findByRestaurantIdOrderByCreatedAtDesc(restaurantId)
                .stream()
                .map(this::toResponse)
                .toList();
    }

    private ReviewResponse toResponse(Review review) {
        return new ReviewResponse(
                review.getId(),
                review.getRestaurant().getId(),
                review.getReservation().getId(),
                review.getCustomer().getId(),
                review.getRating(),
                review.getComment(),
                review.getCreatedAt()
        );
    }
}
