package com.restaurant.reservation_api.repository;

import com.restaurant.reservation_api.model.entity.Reservation;
import com.restaurant.reservation_api.model.enums.ReservationStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface ReservationRepository extends JpaRepository<Reservation, Long> {
    List<Reservation> findByCustomerIdOrderByReservationDateTimeDesc(Long customerId);

    List<Reservation> findByStatus(ReservationStatus status);

    /**
     * Finds potentially conflicting reservations for a table within a time range.
     * Queries reservations with start times in [startTime - duration, endTime) to capture all possible overlaps.
     * Actual overlap verification is done in Java code using interval intersection logic.
     */
    @Query("SELECT r FROM Reservation r WHERE r.table.id = :tableId " +
           "AND r.status IN :statuses " +
           "AND r.reservationDateTime < :endTime " +
           "AND r.reservationDateTime >= :startTimeMinusDuration")
    List<Reservation> findConflictingReservations(
            @Param("tableId") Long tableId,
            @Param("statuses") List<ReservationStatus> statuses,
            @Param("startTime") LocalDateTime startTime,
            @Param("endTime") LocalDateTime endTime,
            @Param("startTimeMinusDuration") LocalDateTime startTimeMinusDuration
    );

    @Query("SELECT r FROM Reservation r JOIN FETCH r.table t JOIN FETCH t.restaurant " +
           "WHERE t.restaurant.id = :restaurantId " +
           "AND r.reservationDateTime >= :dateStart " +
           "AND r.reservationDateTime < :dateEnd")
    List<Reservation> findByRestaurantIdAndDate(
            @Param("restaurantId") Long restaurantId,
            @Param("dateStart") LocalDateTime dateStart,
            @Param("dateEnd") LocalDateTime dateEnd
    );
}

