package com.restaurant.reservation_api.service;

import com.restaurant.reservation_api.dto.request.CreateReviewRequest;
import com.restaurant.reservation_api.dto.response.ReviewResponse;
import com.restaurant.reservation_api.enums.ReservationStatus;
import com.restaurant.reservation_api.exception.BadRequestException;
import com.restaurant.reservation_api.exception.ResourceNotFoundException;
import com.restaurant.reservation_api.model.Customer;
import com.restaurant.reservation_api.model.Restaurant;
import com.restaurant.reservation_api.model.Review;
import com.restaurant.reservation_api.repository.CustomerRepository;
import com.restaurant.reservation_api.repository.ReservationRepository;
import com.restaurant.reservation_api.repository.RestaurantRepository;
import com.restaurant.reservation_api.repository.ReviewRepository;
import com.restaurant.reservation_api.util.AppConstants;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class ReviewService {

    private final ReviewRepository reviewRepository;
    private final CustomerRepository customerRepository;
    private final RestaurantRepository restaurantRepository;
    private final ReservationRepository reservationRepository;

    public ReviewService(ReviewRepository reviewRepository,
            CustomerRepository customerRepository,
            RestaurantRepository restaurantRepository,
            ReservationRepository reservationRepository) {
        this.reviewRepository = reviewRepository;
        this.customerRepository = customerRepository;
        this.restaurantRepository = restaurantRepository;
        this.reservationRepository = reservationRepository;
    }

    @Transactional
    public ReviewResponse createReview(CreateReviewRequest request) {
        Customer customer = customerRepository.findById(request.getCustomerId())
                .orElseThrow(
                        () -> new ResourceNotFoundException(AppConstants.CUSTOMER_NOT_FOUND + request.getCustomerId()));

        Restaurant restaurant = restaurantRepository.findById(request.getRestaurantId())
                .orElseThrow(() -> new ResourceNotFoundException(
                        AppConstants.RESTAURANT_NOT_FOUND + request.getRestaurantId()));

        boolean hasVisited = reservationRepository.findByCustomerId(customer.getId()).stream()
                .anyMatch(r -> r.getTable().getRestaurant().getId().equals(restaurant.getId())
                        && r.getStatus() == ReservationStatus.CONFIRMED
                        && !r.getReservationDate().isAfter(java.time.LocalDate.now()));

        if (!hasVisited) {
            throw new BadRequestException("You can only review restaurants you have visited (Confirmed Reservation).");
        }

        Review review = new Review(request.getRating(), request.getComment(), customer, restaurant);
        Review savedReview = reviewRepository.save(review);

        return mapToResponse(savedReview);
    }

    public List<ReviewResponse> getReviewsByRestaurant(Long restaurantId) {
        if (!restaurantRepository.existsById(restaurantId)) {
            throw new ResourceNotFoundException(AppConstants.RESTAURANT_NOT_FOUND + restaurantId);
        }

        return reviewRepository.findByRestaurantIdOrderByCreatedAtDesc(restaurantId).stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    private ReviewResponse mapToResponse(Review review) {
        ReviewResponse response = new ReviewResponse();
        response.setId(review.getId());
        response.setCustomerName(review.getCustomer().getFirstName() + " " + review.getCustomer().getLastName());
        response.setRating(review.getRating());
        response.setComment(review.getComment());
        response.setCreatedAt(review.getCreatedAt());
        return response;
    }
}