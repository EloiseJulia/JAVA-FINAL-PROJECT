package com.restaurant.reservation_api.repository;

import com.restaurant.reservation_api.entity.Review;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ReviewRepository extends JpaRepository<Review, Long> {
    boolean existsByCustomerIdAndRestaurantId(Long customerId, Long restaurantId);
    
    List<Review> findByRestaurantId(Long restaurantId);
    
    List<Review> findByCustomerId(Long customerId);
}