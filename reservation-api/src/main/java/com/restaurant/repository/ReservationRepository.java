package com.restaurant.repository;

import com.restaurant.model.Reservation;
import com.restaurant.model.ReservationStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

/**
 * Repository interface for Reservation entity.
 * Provides CRUD operations and custom query methods for reservation management.
 */
@Repository
public interface ReservationRepository extends JpaRepository<Reservation, Long> {

    /**
     * Find all reservations for a specific customer.
     */
    List<Reservation> findByCustomerId(Long customerId);

    /**
     * Find all reservations for a specific table on a specific date.
     */
    List<Reservation> findByTableIdAndReservationDate(Long tableId, LocalDate date);

    /**
     * Find all reservations for a restaurant on a specific date.
     */
    @Query("SELECT r FROM Reservation r WHERE r.table.restaurant.id = :restaurantId AND r.reservationDate = :date")
    List<Reservation> findByRestaurantIdAndDate(
            @Param("restaurantId") Long restaurantId,
            @Param("date") LocalDate date
    );

    /**
     * Find reservations by status.
     */
    List<Reservation> findByStatus(ReservationStatus status);

    /**
     * Find reservations for a customer with a specific status.
     */
    List<Reservation> findByCustomerIdAndStatus(Long customerId, ReservationStatus status);

    /**
     * Check if there's a conflicting reservation for a table at a specific date and time.
     * A conflict occurs if the time slots overlap.
     */
    @Query("SELECT r FROM Reservation r WHERE r.table.id = :tableId " +
           "AND r.reservationDate = :date " +
           "AND r.status NOT IN ('CANCELLED', 'COMPLETED') " +
           "AND ((r.reservationTime <= :startTime AND :startTime < FUNCTION('ADDTIME', r.reservationTime, '02:00:00')) " +
           "OR (r.reservationTime < :endTime AND :endTime <= FUNCTION('ADDTIME', r.reservationTime, '02:00:00')) " +
           "OR (:startTime <= r.reservationTime AND r.reservationTime < :endTime))")
    List<Reservation> findConflictingReservations(
            @Param("tableId") Long tableId,
            @Param("date") LocalDate date,
            @Param("startTime") LocalTime startTime,
            @Param("endTime") LocalTime endTime
    );

    /**
     * Simple check for existing active reservations on a table at a specific date and time.
     */
    @Query("SELECT COUNT(r) > 0 FROM Reservation r WHERE r.table.id = :tableId " +
           "AND r.reservationDate = :date " +
           "AND r.reservationTime = :time " +
           "AND r.status NOT IN ('CANCELLED', 'COMPLETED')")
    boolean existsActiveReservation(
            @Param("tableId") Long tableId,
            @Param("date") LocalDate date,
            @Param("time") LocalTime time
    );

    /**
     * Find all active reservations (not cancelled or completed) for a table on a date.
     */
    @Query("SELECT r FROM Reservation r WHERE r.table.id = :tableId " +
           "AND r.reservationDate = :date " +
           "AND r.status NOT IN ('CANCELLED', 'COMPLETED')")
    List<Reservation> findActiveReservationsByTableAndDate(
            @Param("tableId") Long tableId,
            @Param("date") LocalDate date
    );
}
