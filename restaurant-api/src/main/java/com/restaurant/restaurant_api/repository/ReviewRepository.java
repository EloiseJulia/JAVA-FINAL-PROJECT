package com.restaurant.restaurant_api.repository;

import com.restaurant.restaurant_api.model.Review;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface ReviewRepository extends JpaRepository<Review, Long> {
    List<Review> findByRestaurantId(Long restaurantId);

    boolean existsByCustomerIdAndRestaurantId(Long customerId, Long restaurantId);
}