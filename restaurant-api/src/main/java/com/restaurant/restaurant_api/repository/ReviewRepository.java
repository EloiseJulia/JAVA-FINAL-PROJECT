package com.restaurant.restaurant_api.repository;

import com.restaurant.restaurant_api.model.entity.Review;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ReviewRepository extends JpaRepository<Review, Long> {
}
