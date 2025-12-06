package com.restaurant.reservation_api.repository;

import java.time.LocalDateTime;
import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.restaurant.reservation_api.enums.ReservationStatus;
import com.restaurant.reservation_api.model.Reservation;

@Repository
public interface ReservationRepository extends JpaRepository<Reservation, Long> {
        List<Reservation> findByCustomerId(Long customerId);

        List<Reservation> findByTableIdAndReservationTimeBetweenAndStatusNot(
                        Long tableId,
                        LocalDateTime start,
                        LocalDateTime end,
                        ReservationStatus status);

        @Query("""
                            SELECT COUNT(r) > 0
                            FROM Reservation r
                            WHERE r.customer.id = :customerId
                            AND r.table.restaurant.id = :restaurantId
                            AND r.status = :status
                        """)
        boolean hasCompletedReservation(
                        @Param("customerId") Long customerId,
                        @Param("restaurantId") Long restaurantId,
                        @Param("status") ReservationStatus status);
}