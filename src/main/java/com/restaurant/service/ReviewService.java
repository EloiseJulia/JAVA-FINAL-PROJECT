package com.restaurant.service;

import com.restaurant.dto.request.CreateReviewRequest;
import com.restaurant.dto.response.ReviewResponse;
import com.restaurant.exception.ConflictException;
import com.restaurant.exception.ResourceNotFoundException;
import com.restaurant.exception.ValidationException;
import com.restaurant.model.Reservation;
import com.restaurant.model.ReservationStatus;
import com.restaurant.model.Review;
import com.restaurant.repository.ReservationRepository;
import com.restaurant.repository.ReviewRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
@Transactional
public class ReviewService {
    
    private static final String REVIEW_ALREADY_EXISTS = "Review already exists for this reservation";
    private static final String RESERVATION_NOT_COMPLETED = "Can only review completed reservations";
    
    private final ReviewRepository reviewRepository;
    private final ReservationRepository reservationRepository;
    private final CustomerService customerService;
    private final RestaurantService restaurantService;
    
    public ReviewService(
        ReviewRepository reviewRepository,
        ReservationRepository reservationRepository,
        CustomerService customerService,
        RestaurantService restaurantService
    ) {
        this.reviewRepository = reviewRepository;
        this.reservationRepository = reservationRepository;
        this.customerService = customerService;
        this.restaurantService = restaurantService;
    }
    
    public ReviewResponse createReview(CreateReviewRequest request, Long customerId) {
        Reservation reservation = findReservationById(request.reservationId());
        
        if (reservation.getStatus() != ReservationStatus.COMPLETED) {
            throw new ValidationException(RESERVATION_NOT_COMPLETED);
        }
        
        if (!reservation.getCustomer().getId().equals(customerId)) {
            throw new ValidationException("Can only review your own reservations");
        }
        
        if (reviewRepository.findByReservationId(request.reservationId()).isPresent()) {
            throw new ConflictException(REVIEW_ALREADY_EXISTS);
        }
        
        Review review = new Review(
            request.rating(),
            request.comment(),
            reservation.getTable().getRestaurant(),
            reservation.getCustomer(),
            reservation
        );
        
        Review saved = reviewRepository.save(review);
        return mapToResponse(saved);
    }
    
    @Transactional(readOnly = true)
    public List<ReviewResponse> getRestaurantReviews(Long restaurantId) {
        restaurantService.findRestaurantById(restaurantId);
        return reviewRepository.findByRestaurantId(restaurantId).stream()
            .map(this::mapToResponse)
            .collect(Collectors.toList());
    }
    
    @Transactional(readOnly = true)
    public List<ReviewResponse> getCustomerReviews(Long customerId) {
        customerService.findCustomerById(customerId);
        return reviewRepository.findByCustomerId(customerId).stream()
            .map(this::mapToResponse)
            .collect(Collectors.toList());
    }
    
    @Transactional(readOnly = true)
    public Double getAverageRating(Long restaurantId) {
        restaurantService.findRestaurantById(restaurantId);
        return reviewRepository.findAverageRatingByRestaurantId(restaurantId);
    }
    
    private Reservation findReservationById(Long id) {
        return reservationRepository.findById(id)
            .orElseThrow(() -> new ResourceNotFoundException("Reservation not found with ID: " + id));
    }
    
    private ReviewResponse mapToResponse(Review review) {
        return new ReviewResponse(
            review.getId(),
            review.getRating(),
            review.getComment(),
            review.getCreatedAt(),
            review.getRestaurant().getId(),
            review.getRestaurant().getName(),
            review.getCustomer().getId(),
            review.getCustomer().getName(),
            review.getReservation().getId()
        );
    }
}

