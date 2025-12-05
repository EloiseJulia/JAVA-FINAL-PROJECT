package com.restaurant.reservation.repository;

import com.restaurant.reservation.model.Reservation;
import com.restaurant.reservation.model.ReservationStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface ReservationRepository extends JpaRepository<Reservation, Long> {
    
    List<Reservation> findByCustomerId(Long customerId);

    @Query("SELECT r FROM Reservation r WHERE r.table.id = :tableId " +
           "AND r.status <> 'CANCELLED' " +
           "AND r.reservationDateTime < :endTime " +
           "AND r.reservationDateTime > :startTimeMinusDuration")
    List<Reservation> findOverlappingReservations(
            @Param("tableId") Long tableId, 
            @Param("endTime") LocalDateTime endTime,
            @Param("startTimeMinusDuration") LocalDateTime startTimeMinusDuration);
}
