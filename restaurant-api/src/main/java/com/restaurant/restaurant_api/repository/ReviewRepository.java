// src/main/java/com/restaurant/restaurant_api/repository/ReviewRepository.java
package com.restaurant.restaurant_api.repository;

import com.restaurant.restaurant_api.model.Review;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface ReviewRepository extends JpaRepository<Review, Long> {
    boolean existsByCustomerIdAndRestaurantId(Long customerId, Long restaurantId);

    // ReviewRepository.java
    @Query("SELECT r FROM Review r " +
            "JOIN FETCH r.customer c " +
            "JOIN FETCH r.restaurant res " +
            "WHERE r.id = :id")
    Optional<Review> findWithCustomerAndRestaurantById(@Param("id") Long id);
}