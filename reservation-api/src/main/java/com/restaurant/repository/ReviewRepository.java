package com.restaurant.repository;

import com.restaurant.entity.Reservation;
import com.restaurant.entity.Review;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface ReviewRepository extends JpaRepository<Review, Long> {

    Optional<Review> findByReservation(Reservation reservation);

    List<Review> findByRestaurantId(Long restaurantId);
}


