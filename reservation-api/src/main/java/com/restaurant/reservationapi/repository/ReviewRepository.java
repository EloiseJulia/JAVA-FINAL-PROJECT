package com.restaurant.reservationapi.repository;

import com.restaurant.reservationapi.model.Review;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface ReviewRepository extends JpaRepository<Review, Long> {
    
    List<Review> findByRestaurantId(Long restaurantId);
    
    List<Review> findByCustomerId(Long customerId);
    
    Optional<Review> findByReservationId(Long reservationId);
    
    boolean existsByReservationId(Long reservationId);
}
