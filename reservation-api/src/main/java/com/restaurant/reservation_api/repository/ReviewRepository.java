package com.restaurant.reservation_api.repository;

import com.restaurant.reservation_api.entity.Review;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ReviewRepository extends JpaRepository<Review, Long> {

    // Search by following the path Review -> Reservation -> Table -> Restaurant
    @Query("SELECT r FROM Review r WHERE r.reservation.table.restaurant.id = :restaurantId")
    List<Review> findByRestaurantId(@Param("restaurantId") Long restaurantId);

    // Check if the comment already exists (to prevent duplicate comments).
    boolean existsByReservationId(Long reservationId);
}