package com.restaurant.service;

import com.restaurant.dto.*;
import com.restaurant.model.*;
import com.restaurant.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class ReviewService {

    private final ReviewRepository reviewRepository;
    private final ReservationRepository reservationRepository;
    private final CustomerRepository customerRepository;
    private final RestaurantRepository restaurantRepository;

    public ReviewResponse createReview(CreateReviewRequest request) {
        Reservation reservation = reservationRepository.findById(request.getReservationId())
                .orElseThrow(() -> new RuntimeException("Reservation not found"));

        if (!"COMPLETED".equals(reservation.getStatus())) {
            throw new RuntimeException("Can only review completed reservations. Current status: " +
                    reservation.getStatus());
        }

        if (reviewRepository.existsByReservationId(reservation.getId())) {
            throw new RuntimeException("Already reviewed this reservation");
        }

        if (request.getRating() < 1 || request.getRating() > 5) {
            throw new RuntimeException("Rating must be between 1 and 5 stars");
        }

        Review review = new Review();
        review.setRating(request.getRating());
        review.setComment(request.getComment());
        review.setReviewDate(LocalDateTime.now());
        review.setCustomer(reservation.getCustomer());
        review.setRestaurant(reservation.getTable().getRestaurant());
        review.setReservation(reservation);

        Review saved = reviewRepository.save(review);
        return convertToResponse(saved);
    }

    public List<ReviewResponse> getRestaurantReviews(Long restaurantId) {
        restaurantRepository.findById(restaurantId)
                .orElseThrow(() -> new RuntimeException("Restaurant not found"));

        List<Review> reviews = reviewRepository.findByRestaurantId(restaurantId);
        return reviews.stream()
                .map(this::convertToResponse)
                .sorted((a, b) -> b.getReviewDate().compareTo(a.getReviewDate()))
                .collect(Collectors.toList());
    }

    public List<ReviewResponse> getCustomerReviews(Long customerId) {
        customerRepository.findById(customerId)
                .orElseThrow(() -> new RuntimeException("Customer not found"));

        List<Review> reviews = reviewRepository.findByCustomerId(customerId);
        return reviews.stream()
                .map(this::convertToResponse)
                .collect(Collectors.toList());
    }

    public double calculateAverageRating(Long restaurantId) {
        List<Review> reviews = reviewRepository.findByRestaurantId(restaurantId);
        if (reviews.isEmpty()) {
            return 0.0;
        }

        double sum = reviews.stream()
                .mapToInt(Review::getRating)
                .sum();
        return Math.round((sum / reviews.size()) * 10.0) / 10.0;
    }

    public int getReviewCount(Long restaurantId) {
        return reviewRepository.findByRestaurantId(restaurantId).size();
    }

    private ReviewResponse convertToResponse(Review review) {
        ReviewResponse response = new ReviewResponse();
        response.setId(review.getId());
        response.setRating(review.getRating());
        response.setComment(review.getComment());
        response.setCustomerName(review.getCustomer().getName());
        response.setReviewDate(review.getReviewDate());
        return response;
    }
}