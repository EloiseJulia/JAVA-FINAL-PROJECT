package com.restaurant.reservationapi.repository;

import com.restaurant.reservationapi.model.Reservation;
import com.restaurant.reservationapi.model.ReservationStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface ReservationRepository extends JpaRepository<Reservation, Long> {

    List<Reservation> findByCustomerId(Long customerId);

    List<Reservation> findByTableIdOrderByReservationTimeDesc(Long tableId);

    List<Reservation> findByStatusOrderByReservationTimeAsc(ReservationStatus status);

    @Query("SELECT r FROM Reservation r ORDER BY r.reservationTime DESC")
    List<Reservation> findAllOrderByReservationTimeDesc();

    @Query("SELECT r FROM Reservation r WHERE r.table.id = :tableId " +
            "AND r.status IN :statuses " +
            "AND ((r.reservationTime < :endTime AND r.endTime > :startTime))")
    List<Reservation> findConflictingReservations(@Param("tableId") Long tableId,
                                                  @Param("startTime") LocalDateTime startTime,
                                                  @Param("endTime") LocalDateTime endTime,
                                                  @Param("statuses") List<ReservationStatus> statuses);

    @Query("""
        SELECT r FROM Reservation r WHERE r.table.id = :tableId
          AND r.status IN :statuses
          AND r.reservationTime < :endTime
          AND r.endTime > :startTime
        ORDER BY r.reservationTime ASC
    """)
    List<Reservation> findReservationsWithinTimeRange(
            @Param("tableId") Long tableId,
            @Param("startTime") LocalDateTime startTime,
            @Param("endTime") LocalDateTime endTime,
            @Param("statuses") List<ReservationStatus> statuses
    );
}