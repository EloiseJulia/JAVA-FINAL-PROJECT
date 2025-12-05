package com.restaurant.reservation_api.repository;

import com.restaurant.reservation_api.entity.Review;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface ReviewRepository extends JpaRepository<Review, Long> {
    
    List<Review> findByRestaurantId(Long restaurantId);
    
    @Query("SELECT r FROM Review r WHERE r.customer.id = :customerId " +
           "AND r.restaurant.id = :restaurantId")
    Optional<Review> findByCustomerIdAndRestaurantId(@Param("customerId") Long customerId,
                                                       @Param("restaurantId") Long restaurantId);
}

