package com.restaurant.reservation_api.repository;

import com.restaurant.reservation_api.model.Review;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.util.List;

public interface ReviewRepository extends JpaRepository<Review, Long> {

    @Query("SELECT AVG(r.rating) FROM Review r WHERE r.restaurant.id = :restaurantId")
    Double getAverageRatingByRestaurant(@Param("restaurantId") Long restaurantId);

    @Query("SELECT r.restaurant.id, AVG(r.rating) FROM Review r GROUP BY r.restaurant.id")
    List<Object[]> findAllAverageRatings();

    boolean existsByReservation_Id(Long reservationId);

    List<Review> findByRestaurant_Id(Long restaurantId);
}