package com.restaurant.reservation.repository;

import com.restaurant.reservation.model.Review;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface ReviewRepository extends JpaRepository<Review, Long> {
    List<Review> findByRestaurantId(Long restaurantId);
    List<Review> findByCustomerId(Long customerId);
    boolean existsByReservationId(Long reservationId);

    @Query("""
        SELECT r FROM Review r
        WHERE (:restaurantId IS NULL OR r.restaurant.id = :restaurantId)
          AND (:customerId IS NULL OR r.customer.id = :customerId)
          AND (:reservationId IS NULL OR r.reservation.id = :reservationId)
        """)
    List<Review> findByFilters(@Param("restaurantId") Long restaurantId,
                               @Param("customerId") Long customerId,
                               @Param("reservationId") Long reservationId);
}
