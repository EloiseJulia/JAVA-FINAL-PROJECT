package com.restaurant.reservation_api.service;

import com.restaurant.reservation_api.dto.ReviewDTO;
import com.restaurant.reservation_api.dto.ReviewRequestDTO;
import com.restaurant.reservation_api.entity.*;
import com.restaurant.reservation_api.exception.ResourceNotFoundException;
import com.restaurant.reservation_api.exception.ValidationException;
import com.restaurant.reservation_api.repository.CustomerRepository;
import com.restaurant.reservation_api.repository.ReservationRepository;
import com.restaurant.reservation_api.repository.RestaurantRepository;
import com.restaurant.reservation_api.repository.ReviewRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class ReviewService {

    private final ReviewRepository reviewRepository;
    private final RestaurantRepository restaurantRepository;
    private final ReservationRepository reservationRepository;
    private final CustomerRepository customerRepository;

    @Transactional
    public ReviewDTO createReview(ReviewRequestDTO request, Authentication authentication) {
        String username = authentication.getName();
        Customer customer = customerRepository.findByEmail(username + "@example.com")
                .orElseThrow(() -> new ResourceNotFoundException("Customer not found"));

        Restaurant restaurant = restaurantRepository.findById(request.getRestaurantId())
                .orElseThrow(() -> new ResourceNotFoundException("Restaurant not found"));

        List<Reservation> reservations = reservationRepository.findByCustomerId(customer.getId());
        boolean hasCompletedReservation = reservations.stream()
                .anyMatch(reservation -> {
                    Restaurant reservationRestaurant = reservation.getTable().getRestaurant();
                    return reservationRestaurant.getId().equals(request.getRestaurantId()) &&
                           reservation.getStatus() == ReservationStatus.COMPLETED;
                });

        if (!hasCompletedReservation) {
            throw new ValidationException("Only customers who have confirmed a reservation and completed their meal can leave a review.");
        }

        Review review = new Review();
        review.setCustomer(customer);
        review.setRestaurant(restaurant);
        review.setRating(request.getRating());
        review.setComment(request.getComment());
        review.setCreatedAt(LocalDateTime.now());

        Review saved = reviewRepository.save(review);
        return new ReviewDTO(
                saved.getId(),
                saved.getCustomer().getId(),
                saved.getRestaurant().getId(),
                saved.getRating(),
                saved.getComment()
        );
    }
}