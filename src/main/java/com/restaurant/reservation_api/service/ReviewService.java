package com.restaurant.reservation_api.service;

import com.restaurant.reservation_api.dto.CreateReviewRequest;
import com.restaurant.reservation_api.dto.CustomerDTO;
import com.restaurant.reservation_api.dto.ReviewDTO;
import com.restaurant.reservation_api.entity.Customer;
import com.restaurant.reservation_api.entity.Reservation;
import com.restaurant.reservation_api.entity.ReservationStatus;
import com.restaurant.reservation_api.entity.Restaurant;
import com.restaurant.reservation_api.entity.Review;
import com.restaurant.reservation_api.exception.BusinessRuleException;
import com.restaurant.reservation_api.exception.ResourceNotFoundException;
import com.restaurant.reservation_api.repository.CustomerRepository;
import com.restaurant.reservation_api.repository.ReservationRepository;
import com.restaurant.reservation_api.repository.RestaurantRepository;
import com.restaurant.reservation_api.repository.ReviewRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
@Transactional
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
    
    public ReviewDTO createReview(Long customerId, CreateReviewRequest request) {
        Customer customer = customerRepository.findById(customerId)
            .orElseThrow(() -> new ResourceNotFoundException("Customer not found with id: " + customerId));
        
        Restaurant restaurant = restaurantRepository.findById(request.restaurantId())
            .orElseThrow(() -> new ResourceNotFoundException("Restaurant not found with id: " + request.restaurantId()));
        
        validateCustomerCanReview(customerId, request.restaurantId());
        
        if (reviewRepository.findByCustomerIdAndRestaurantId(customerId, request.restaurantId()).isPresent()) {
            throw new BusinessRuleException("You have already reviewed this restaurant");
        }
        
        Review review = new Review(
            customer,
            restaurant,
            request.rating(),
            request.comment()
        );
        
        Review saved = reviewRepository.save(review);
        return convertToDTO(saved);
    }
    
    public List<ReviewDTO> getRestaurantReviews(Long restaurantId) {
        return reviewRepository.findByRestaurantId(restaurantId).stream()
            .map(this::convertToDTO)
            .collect(Collectors.toList());
    }
    
    private void validateCustomerCanReview(Long customerId, Long restaurantId) {
        List<Reservation> reservations = reservationRepository.findByCustomerId(customerId);
        
        boolean hasCompletedReservation = reservations.stream()
            .anyMatch(r -> r.getTable().getRestaurant().getId().equals(restaurantId) &&
                          r.getStatus() == ReservationStatus.COMPLETED);
        
        if (!hasCompletedReservation) {
            throw new BusinessRuleException(
                "Only customers who have completed a reservation can leave a review"
            );
        }
    }
    
    private ReviewDTO convertToDTO(Review review) {
        CustomerDTO customerDTO = new CustomerDTO(
            review.getCustomer().getId(),
            review.getCustomer().getFirstName(),
            review.getCustomer().getLastName(),
            review.getCustomer().getEmail(),
            review.getCustomer().getPhone()
        );
        
        return new ReviewDTO(
            review.getId(),
            customerDTO,
            review.getRestaurant().getId(),
            review.getRating(),
            review.getComment(),
            review.getCreatedAt()
        );
    }
}

