package com.restaurant.repository;

import com.restaurant.model.Reservation;
import com.restaurant.model.ReservationStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.Arrays;
import java.util.List;

/**
 * Repository for Reservation entity.
 * Provides CRUD operations and custom queries for reservation management.
 */
@Repository
public interface ReservationRepository extends JpaRepository<Reservation, Long> {

    /**
     * Find all reservations for a specific customer.
     */
    List<Reservation> findByCustomerId(Long customerId);

    /**
     * Find all reservations for a specific customer ordered by date and time.
     */
    List<Reservation> findByCustomerIdOrderByReservationDateDescReservationTimeDesc(Long customerId);

    /**
     * Find all reservations for a specific table.
     */
    List<Reservation> findByTableId(Long tableId);

    /**
     * Find reservations by status.
     */
    List<Reservation> findByStatus(ReservationStatus status);

    /**
     * Find reservations for a specific date.
     */
    List<Reservation> findByReservationDate(LocalDate date);

    /**
     * Find reservations for a restaurant on a specific date.
     */
    @Query("SELECT r FROM Reservation r WHERE r.table.restaurant.id = :restaurantId " +
           "AND r.reservationDate = :date ORDER BY r.reservationTime")
    List<Reservation> findByRestaurantAndDate(
            @Param("restaurantId") Long restaurantId,
            @Param("date") LocalDate date);

    /**
     * Find reservations for a specific table on a specific date.
     */
    List<Reservation> findByTableIdAndReservationDate(Long tableId, LocalDate date);

    /**
     * Check if a conflicting reservation exists with specified statuses.
     * A conflict occurs when the same table has a reservation with given status
     * at the same date and time.
     */
    @Query("SELECT CASE WHEN COUNT(r) > 0 THEN true ELSE false END " +
           "FROM Reservation r WHERE r.table.id = :tableId " +
           "AND r.reservationDate = :date " +
           "AND r.reservationTime = :time " +
           "AND r.status IN :statuses")
    boolean existsConflictingReservation(
            @Param("tableId") Long tableId,
            @Param("date") LocalDate date,
            @Param("time") LocalTime time,
            @Param("statuses") List<ReservationStatus> statuses);

    /**
     * Check if a conflicting active reservation exists (PENDING or CONFIRMED).
     * Convenience method using default active statuses.
     */
    default boolean existsConflictingActiveReservation(Long tableId, LocalDate date, LocalTime time) {
        return existsConflictingReservation(tableId, date, time,
                Arrays.asList(ReservationStatus.PENDING, ReservationStatus.CONFIRMED));
    }

    /**
     * Check if a conflicting reservation exists, excluding a specific reservation.
     * Used for update operations.
     */
    @Query("SELECT CASE WHEN COUNT(r) > 0 THEN true ELSE false END " +
           "FROM Reservation r WHERE r.table.id = :tableId " +
           "AND r.reservationDate = :date " +
           "AND r.reservationTime = :time " +
           "AND r.status IN :statuses " +
           "AND r.id != :excludeId")
    boolean existsConflictingReservationExcluding(
            @Param("tableId") Long tableId,
            @Param("date") LocalDate date,
            @Param("time") LocalTime time,
            @Param("excludeId") Long excludeId,
            @Param("statuses") List<ReservationStatus> statuses);

    /**
     * Check if a conflicting active reservation exists, excluding a specific reservation.
     * Convenience method using default active statuses.
     */
    default boolean existsConflictingActiveReservationExcluding(
            Long tableId, LocalDate date, LocalTime time, Long excludeId) {
        return existsConflictingReservationExcluding(tableId, date, time, excludeId,
                Arrays.asList(ReservationStatus.PENDING, ReservationStatus.CONFIRMED));
    }

    /**
     * Find all reservations for a restaurant.
     */
    @Query("SELECT r FROM Reservation r WHERE r.table.restaurant.id = :restaurantId " +
           "ORDER BY r.reservationDate DESC, r.reservationTime DESC")
    List<Reservation> findByRestaurantId(@Param("restaurantId") Long restaurantId);

    /**
     * Find reservations for a restaurant with specific status.
     */
    @Query("SELECT r FROM Reservation r WHERE r.table.restaurant.id = :restaurantId " +
           "AND r.status = :status ORDER BY r.reservationDate, r.reservationTime")
    List<Reservation> findByRestaurantIdAndStatus(
            @Param("restaurantId") Long restaurantId,
            @Param("status") ReservationStatus status);

    /**
     * Find upcoming reservations for a customer (today and future dates) with specified statuses.
     */
    @Query("SELECT r FROM Reservation r WHERE r.customer.id = :customerId " +
           "AND r.reservationDate >= :today " +
           "AND r.status IN :statuses " +
           "ORDER BY r.reservationDate, r.reservationTime")
    List<Reservation> findUpcomingReservations(
            @Param("customerId") Long customerId,
            @Param("today") LocalDate today,
            @Param("statuses") List<ReservationStatus> statuses);

    /**
     * Find upcoming active reservations for a customer (PENDING or CONFIRMED).
     * Convenience method using default active statuses.
     */
    default List<Reservation> findUpcomingActiveReservations(Long customerId, LocalDate today) {
        return findUpcomingReservations(customerId, today,
                Arrays.asList(ReservationStatus.PENDING, ReservationStatus.CONFIRMED));
    }

    /**
     * Count reservations by status for a restaurant.
     */
    @Query("SELECT COUNT(r) FROM Reservation r WHERE r.table.restaurant.id = :restaurantId " +
           "AND r.status = :status")
    long countByRestaurantIdAndStatus(
            @Param("restaurantId") Long restaurantId,
            @Param("status") ReservationStatus status);
}

