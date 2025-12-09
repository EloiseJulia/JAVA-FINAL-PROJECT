package com.restaurant.reservation_api.repository;

import com.restaurant.reservation_api.model.Reservation;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface ReservationRepository extends JpaRepository<Reservation, Long> {

    // find all non-canceled reservations for a certain customer.
    List<Reservation> findByCustomerIdAndStatusNot(Long customerId, Reservation.Status status);

    // [core] Check if there is any conflicting reservation for a certain table within the specified time period (excluding those that have been cancelled).
    @Query("""

            SELECT r FROM Reservation r 
            WHERE r.table.id = :tableId 
          AND r.status != com.restaurant.reservation_api.model.Reservation.Status.CANCELLED
          AND r.reservationTime < :endTime 
          AND r.reservationEndTime > :startTime
        """)
    List<Reservation> findConflictingReservations(
            @Param("tableId") Long tableId,
            @Param("startTime") LocalDateTime startTime,
            @Param("endTime") LocalDateTime endTime
    );

    // find all reservations for a certain restaurant at a certain time (for overall availability analysis)
    @Query("""
        SELECT r FROM Reservation r 
        WHERE r.table.restaurant.id = :restaurantId
          AND r.status != com.restaurant.reservation_api.model.Reservation.Status.CANCELLED
          AND r.reservationTime < :endTime 
          AND r.reservationEndTime > :startTime
        """)
    List<Reservation> findReservationsByRestaurantAndTimeSlot(
            @Param("restaurantId") Long restaurantId,
            @Param("startTime") LocalDateTime startTime,
            @Param("endTime") LocalDateTime endTime
    );
}
