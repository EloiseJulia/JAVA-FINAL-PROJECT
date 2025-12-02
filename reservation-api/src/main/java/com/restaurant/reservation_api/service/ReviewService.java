package com.restaurant.reservation_api.service;

import com.restaurant.reservation_api.config.Constants;
import com.restaurant.reservation_api.dto.request.CreateReviewRequest;

import static com.restaurant.reservation_api.config.Constants.DEFAULT_AVERAGE_RATING;
import com.restaurant.reservation_api.dto.response.ReviewResponse;
import com.restaurant.reservation_api.exception.ConflictException;
import com.restaurant.reservation_api.exception.ResourceNotFoundException;
import com.restaurant.reservation_api.exception.ValidationException;
import com.restaurant.reservation_api.model.entity.Customer;
import com.restaurant.reservation_api.model.entity.Reservation;
import com.restaurant.reservation_api.model.entity.Review;
import com.restaurant.reservation_api.model.enums.ReservationStatus;
import com.restaurant.reservation_api.repository.ReviewRepository;
import com.restaurant.reservation_api.repository.ReservationRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional
public class ReviewService {

    private final ReviewRepository reviewRepository;
    private final CustomerService customerService;
    private final ReservationRepository reservationRepository;

    public ReviewService(ReviewRepository reviewRepository,
                         CustomerService customerService,
                         ReservationRepository reservationRepository) {
        this.reviewRepository = reviewRepository;
        this.customerService = customerService;
        this.reservationRepository = reservationRepository;
    }

    /**
     * Creates a review for a completed reservation.
     * Validates that the customer owns the reservation and it's in COMPLETED status.
     * Prevents duplicate reviews for the same reservation.
     */
    public ReviewResponse createReview(CreateReviewRequest request, Long customerId) {
        Customer customer = customerService.getCustomerEntity(customerId);
        Reservation reservation = reservationRepository.findById(request.reservationId())
                .orElseThrow(() -> new ResourceNotFoundException("Reservation with id " + request.reservationId() + " not found"));
        
        validateReviewEligibility(reservation, customerId);
        
        if (reviewRepository.findByReservationId(request.reservationId()).isPresent()) {
            throw new ConflictException("Review already exists for this reservation");
        }
        
        Review review = new Review();
        review.setRating(request.rating());
        review.setComment(request.comment());
        review.setCustomer(customer);
        review.setRestaurant(reservation.getTable().getRestaurant());
        review.setReservation(reservation);
        
        Review savedReview = reviewRepository.save(review);
        return mapToResponse(savedReview);
    }

    @Transactional(readOnly = true)
    public List<ReviewResponse> getReviewsByRestaurant(Long restaurantId) {
        return reviewRepository.findByRestaurantIdOrderByCreatedAtDesc(restaurantId).stream()
                .map(this::mapToResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public List<ReviewResponse> getReviewsByCustomer(Long customerId) {
        return reviewRepository.findByCustomerIdOrderByCreatedAtDesc(customerId).stream()
                .map(this::mapToResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public Double getAverageRating(Long restaurantId) {
        Double average = reviewRepository.calculateAverageRating(restaurantId);
        return average != null ? average : DEFAULT_AVERAGE_RATING;
    }

    /**
     * Validates that a customer can review a reservation:
     * - Customer must own the reservation
     * - Reservation must be in COMPLETED status
     */
    private void validateReviewEligibility(Reservation reservation, Long customerId) {
        if (!reservation.getCustomer().getId().equals(customerId)) {
            throw new ValidationException("Customer can only review their own reservations");
        }
        
        if (reservation.getStatus() != ReservationStatus.COMPLETED) {
            throw new ValidationException("Can only review completed reservations");
        }
    }

    private ReviewResponse mapToResponse(Review review) {
        return new ReviewResponse(
                review.getId(),
                review.getRating(),
                review.getComment(),
                review.getCustomer().getId(),
                review.getRestaurant().getId(),
                review.getReservation().getId(),
                review.getCreatedAt()
        );
    }
}

