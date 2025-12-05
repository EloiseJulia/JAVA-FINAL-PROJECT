package com.restaurant.reservation_api.service;

import com.restaurant.reservation_api.dto.request.CreateReviewRequest;
import com.restaurant.reservation_api.dto.response.ReviewResponse;
import com.restaurant.reservation_api.exception.BusinessException;
import com.restaurant.reservation_api.exception.ConflictException;
import com.restaurant.reservation_api.exception.ResourceNotFoundException;
import com.restaurant.reservation_api.model.Customer;
import com.restaurant.reservation_api.model.Restaurant;
import com.restaurant.reservation_api.model.Review;
import com.restaurant.reservation_api.repository.CustomerRepository;
import com.restaurant.reservation_api.repository.ReservationRepository;
import com.restaurant.reservation_api.repository.RestaurantRepository;
import com.restaurant.reservation_api.repository.ReviewRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Service
@Transactional
@RequiredArgsConstructor
public class ReviewService {

    private final ReviewRepository reviewRepository;
    private final RestaurantRepository restaurantRepository;
    private final CustomerRepository customerRepository;
    private final ReservationRepository reservationRepository;

    private static final int MAX_REVIEW_UPDATE_HOURS = 24;

    public ReviewResponse createReview(Long customerId, CreateReviewRequest request) {
        validateReviewCreation(customerId, request);

        Restaurant restaurant = findRestaurantById(request.restaurantId());
        Customer customer = findCustomerById(customerId);

        Review review = new Review();
        review.setRestaurant(restaurant);
        review.setCustomer(customer);
        review.setRating(request.rating());
        review.setComment(request.comment());

        Review savedReview = reviewRepository.save(review);
        return mapToReviewResponse(savedReview);
    }

    private void validateReviewCreation(Long customerId, CreateReviewRequest request) {
        boolean hasCompletedReservation = reservationRepository
                .existsCompletedReservation(customerId, request.restaurantId());

        if (!hasCompletedReservation) {
            throw new BusinessException(
                    "You can only review restaurants where you have completed a reservation");
        }

        if (reviewRepository.existsByCustomerIdAndRestaurantId(customerId, request.restaurantId())) {
            throw new ConflictException("You have already reviewed this restaurant");
        }

        if (request.rating() < 1 || request.rating() > 5) {
            throw new BusinessException("Rating must be between 1 and 5");
        }
    }

    public List<ReviewResponse> getRestaurantReviews(Long restaurantId) {
        List<Review> reviews = reviewRepository.findByRestaurantIdOrderByCreatedAtDesc(restaurantId);
        return reviews.stream()
                .map(this::mapToReviewResponse)
                .collect(Collectors.toList());
    }

    public List<ReviewResponse> getCustomerReviews(Long customerId) {
        List<Review> reviews = reviewRepository.findByCustomerId(customerId);
        return reviews.stream()
                .map(this::mapToReviewResponse)
                .collect(Collectors.toList());
    }

    public Double getRestaurantAverageRating(Long restaurantId) {
        Double averageRating = reviewRepository.calculateAverageRating(restaurantId);
        return averageRating != null ? Math.round(averageRating * 10.0) / 10.0 : 0.0;
    }

    public ReviewResponse updateReview(Long reviewId, Long customerId, CreateReviewRequest request) {
        Review review = findReviewById(reviewId);

        if (!review.getCustomer().getId().equals(customerId)) {
            throw new BusinessException("You can only update your own reviews");
        }

        if (review.getCreatedAt().isBefore(LocalDateTime.now().minusHours(MAX_REVIEW_UPDATE_HOURS))) {
            throw new BusinessException(
                    String.format("Reviews can only be updated within %d hours of creation",
                            MAX_REVIEW_UPDATE_HOURS));
        }

        review.setRating(request.rating());
        review.setComment(request.comment());

        Review updatedReview = reviewRepository.save(review);
        return mapToReviewResponse(updatedReview);
    }

    public void deleteReview(Long reviewId, Long customerId) {
        Review review = findReviewById(reviewId);

        if (!review.getCustomer().getId().equals(customerId)) {
            throw new BusinessException("You can only delete your own reviews");
        }

        reviewRepository.delete(review);
    }

    public ReviewResponse getReviewById(Long reviewId) {
        Review review = findReviewById(reviewId);
        return mapToReviewResponse(review);
    }

    private Review findReviewById(Long id) {
        return reviewRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Review not found with id: " + id));
    }

    private Restaurant findRestaurantById(Long id) {
        return restaurantRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Restaurant not found with id: " + id));
    }

    private Customer findCustomerById(Long id) {
        return customerRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Customer not found with id: " + id));
    }

    private ReviewResponse mapToReviewResponse(Review review) {
        return new ReviewResponse(
                review.getId(),
                review.getRating(),
                review.getComment(),
                review.getCreatedAt().toString(),
                review.getUpdatedAt() != null ? review.getUpdatedAt().toString() : null,
                new com.restaurant.reservation_api.dto.response.CustomerResponse(
                        review.getCustomer().getId(),
                        review.getCustomer().getFullName(),
                        review.getCustomer().getEmail(),
                        review.getCustomer().getPhone()),
                new com.restaurant.reservation_api.dto.response.RestaurantSummary(
                        review.getRestaurant().getId(),
                        review.getRestaurant().getName()));
    }
}