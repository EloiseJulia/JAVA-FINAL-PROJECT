package com.restaurant.repository;

import com.restaurant.model.Review;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/**
 * Repository for Review entity.
 * Provides CRUD operations and custom queries for reviews.
 */
@Repository
public interface ReviewRepository extends JpaRepository<Review, Long> {

    /**
     * Find review by reservation ID.
     * Since Review has a OneToOne relationship with Reservation, this should return at most one review.
     */
    Optional<Review> findByReservationId(Long reservationId);

    /**
     * Check if a review exists for a reservation.
     */
    boolean existsByReservationId(Long reservationId);

    /**
     * Find all reviews for a restaurant.
     * Reviews are accessed through Reservation -> Table -> Restaurant.
     */
    @Query("SELECT r FROM Review r WHERE r.reservation.table.restaurant.id = :restaurantId " +
           "ORDER BY r.createdAt DESC")
    List<Review> findByRestaurantId(@Param("restaurantId") Long restaurantId);

    /**
     * Find all reviews for a customer.
     * Reviews are accessed through Reservation -> Customer.
     */
    @Query("SELECT r FROM Review r WHERE r.reservation.customer.id = :customerId " +
           "ORDER BY r.createdAt DESC")
    List<Review> findByCustomerId(@Param("customerId") Long customerId);

    /**
     * Calculate average rating for a restaurant.
     */
    @Query("SELECT AVG(r.rating) FROM Review r WHERE r.reservation.table.restaurant.id = :restaurantId")
    Double calculateAverageRatingByRestaurantId(@Param("restaurantId") Long restaurantId);

    /**
     * Count reviews for a restaurant.
     */
    @Query("SELECT COUNT(r) FROM Review r WHERE r.reservation.table.restaurant.id = :restaurantId")
    long countByRestaurantId(@Param("restaurantId") Long restaurantId);
}

