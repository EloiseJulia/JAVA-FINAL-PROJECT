package com.restaurant.reservation_api.service;

import java.util.List;
import java.util.stream.Collectors;

import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.restaurant.reservation_api.dto.request.ReviewRequest;
import com.restaurant.reservation_api.dto.response.ReviewResponse;
import com.restaurant.reservation_api.enums.ReservationStatus;
import com.restaurant.reservation_api.enums.Role;
import com.restaurant.reservation_api.exception.*;
import com.restaurant.reservation_api.model.*;
import com.restaurant.reservation_api.repository.*;

@Service
@Transactional
public class ReviewService {

        private final ReviewRepository reviewRepository;
        private final ReservationRepository reservationRepository;
        private final RestaurantRepository restaurantRepository;
        private final CustomerRepository customerRepository;

        public ReviewService(ReviewRepository reviewRepository, ReservationRepository reservationRepository,
                        RestaurantRepository restaurantRepository, CustomerRepository customerRepository) {
                this.reviewRepository = reviewRepository;
                this.reservationRepository = reservationRepository;
                this.restaurantRepository = restaurantRepository;
                this.customerRepository = customerRepository;
        }

        public ReviewResponse createReview(ReviewRequest request, String userEmail) {
                Customer customer = customerRepository.findByEmail(userEmail)
                                .orElseThrow(() -> new ResourceNotFoundException("User not found"));

                Restaurant restaurant = restaurantRepository.findById(request.getRestaurantId())
                                .orElseThrow(() -> new ResourceNotFoundException("Restaurant",
                                                request.getRestaurantId()));

                boolean hasDined = reservationRepository.hasCompletedReservation(
                                customer.getId(),
                                restaurant.getId(),
                                ReservationStatus.COMPLETED);

                if (!hasDined) {
                        throw new ConflictException("You can only review restaurants after a completed visit.");
                }

                Review review = new Review(request.getRating(), request.getComment(), customer, restaurant);
                reviewRepository.save(review);

                return new ReviewResponse(
                                review.getId(), customer.getUserName(), review.getRating(), review.getComment(),
                                review.getCreatedAt());
        }

        public List<ReviewResponse> getReviewsByRestaurant(Long restaurantId) {
                if (!restaurantRepository.existsById(restaurantId)) {
                        throw new ResourceNotFoundException("Restaurant", restaurantId);
                }

                return reviewRepository.findByRestaurantId(restaurantId).stream()
                                .map(review -> new ReviewResponse(
                                                review.getId(),
                                                review.getCustomer().getUserName(),
                                                review.getRating(),
                                                review.getComment(),
                                                review.getCreatedAt()))
                                .collect(Collectors.toList());
        }

        public void deleteReview(Long reviewId, String currentUserEmail) {
                Review review = reviewRepository.findById(reviewId)
                                .orElseThrow(() -> new ResourceNotFoundException("Review not found"));

                Customer currentUser = customerRepository.findByEmail(currentUserEmail)
                                .orElseThrow(() -> new ResourceNotFoundException("User not found"));

                boolean isOwner = review.getCustomer().getEmail().equals(currentUserEmail);
                boolean isAdmin = currentUser.getRole() == Role.ADMIN;

                if (!isOwner && !isAdmin) {
                        throw new AccessDeniedException(
                                        "You do not have permission to delete this review");
                }

                reviewRepository.delete(review);
        }
}
