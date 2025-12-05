package com.restaurant.repository;

import com.restaurant.model.Review;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ReviewRepository extends JpaRepository<Review, Long> {

    Optional<Review> findByReservationId(Long reservationId);

    boolean existsByReservationId(Long reservationId);

    List<Review> findByRestaurantIdOrderByCreatedAtDesc(Long restaurantId);
}
