package com.restaurant.restaurant_api.repository;

import com.restaurant.restaurant_api.model.entity.Review;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface ReviewRepository extends JpaRepository<Review, Long> {
    List<Review> findByRestaurantId(Long restaurantId);

    List<Review> findByCustomerId(Long customerId);

    List<Review> findByCustomerIdAndRestaurantId(Long customerId, Long restaurantId);
}
