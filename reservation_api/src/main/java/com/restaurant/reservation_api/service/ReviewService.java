package com.restaurant.reservation_api.service;

import com.restaurant.reservation_api.exception.BusinessException;
import com.restaurant.reservation_api.exception.ResourceNotFoundException;
import com.restaurant.reservation_api.model.dto.ReviewRequestDTO;
import com.restaurant.reservation_api.model.entity.Reservation;
import com.restaurant.reservation_api.model.entity.Review;
import com.restaurant.reservation_api.model.enums.ReservationStatus;
import com.restaurant.reservation_api.repository.ReservationRepository;
import com.restaurant.reservation_api.repository.ReviewRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class ReviewService {

    private final ReviewRepository reviewRepository;
    private final ReservationRepository reservationRepository;

    public ReviewService(ReviewRepository reviewRepository, ReservationRepository reservationRepository) {
        this.reviewRepository = reviewRepository;
        this.reservationRepository = reservationRepository;
    }

    @Transactional
    public Review addReview(ReviewRequestDTO request) {
        
        Reservation reservation = reservationRepository.findById(request.getReservationId())
                .orElseThrow(() -> new ResourceNotFoundException("Reservation not found"));

        if (reservation.getStatus() != ReservationStatus.COMPLETED) {
            throw new BusinessException("Only COMPLETED reservations can be reviewed.");
        }
        if (reviewRepository.existsByReservationId(request.getReservationId())) {
            throw new BusinessException("You have already reviewed this reservation."); 
        }
        
        Review review = new Review();
        review.setRating(request.getRating());
        review.setComment(request.getComment());
        review.setReservation(reservation);
        review.setCustomer(reservation.getCustomer());
        review.setRestaurant(reservation.getTable().getRestaurant());
        return reviewRepository.save(review);
    }

    public Double getRestaurantAverageRating(Long restaurantId) {
        return reviewRepository.getAverageRating(restaurantId);
    }
}