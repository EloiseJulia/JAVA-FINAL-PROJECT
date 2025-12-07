package com.restaurant.repository;

import com.restaurant.model.Reservation;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDateTime;
import java.util.List;

public interface ReservationRepository extends JpaRepository<Reservation, Long> {
    List<Reservation> findByCustomerId(Long customerId);

    @Query("SELECT r FROM Reservation r WHERE r.table.id = :tableId AND r.reservationTime < :end AND r.reservationTime >= :start")
List<Reservation> findOverlappingReservations(@Param("tableId") Long tableId,
                                              @Param("start") LocalDateTime start,
                                              @Param("end") LocalDateTime end);

@Query("SELECT r.table.id FROM Reservation r WHERE r.table.restaurant.id = :restaurantId AND r.reservationTime < :end AND r.reservationTime >= :start")
List<Long> findBookedTableIds(@Param("restaurantId") Long restaurantId,
                              @Param("start") LocalDateTime start,
                              @Param("end") LocalDateTime end);
}
