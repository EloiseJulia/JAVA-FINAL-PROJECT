package com.restaurant.repository;

import com.restaurant.model.entity.Reservation;
import com.restaurant.model.enums.ReservationStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.List;
import java.util.Optional;

@Repository
public interface ReservationRepository extends JpaRepository<Reservation, Long> {
    
    /**
     * Find reservations by customer ID
     */
    List<Reservation> findByCustomerId(Long customerId);
    
    /**
     * Find reservations by table ID
     */
    List<Reservation> findByTableId(Long tableId);
    
    /**
     * Find reservations by status
     */
    List<Reservation> findByStatus(ReservationStatus status);
    
    /**
     * Find reservations by customer ID and status
     */
    List<Reservation> findByCustomerIdAndStatus(Long customerId, ReservationStatus status);
    
    /**
     * Find reservations by table and date
     */
    @Query("SELECT r FROM Reservation r WHERE r.table.id = :tableId AND r.reservationDate = :date")
    List<Reservation> findByTableAndDate(
            @Param("tableId") Long tableId,
            @Param("date") LocalDate date);
    
    /**
     * Find reservations by restaurant and date
     */
    @Query("SELECT r FROM Reservation r JOIN r.table t WHERE t.restaurant.id = :restaurantId AND r.reservationDate = :date")
    List<Reservation> findByRestaurantAndDate(
            @Param("restaurantId") Long restaurantId,
            @Param("date") LocalDate date);
    
    /**
     * Find conflicting reservations for time slot checking
     * This is the core method for preventing double-booking
     */
    @Query("SELECT r FROM Reservation r WHERE r.table.id = :tableId " +
           "AND r.reservationDate = :date " +
           "AND r.reservationTime < :endTime " +
           "AND r.reservationTime >= :startTime " +
           "AND r.status NOT IN (:excludedStatuses)")
    List<Reservation> findConflictingReservations(
            @Param("tableId") Long tableId,
            @Param("date") LocalDate date,
            @Param("startTime") LocalTime startTime,
            @Param("endTime") LocalTime endTime,
            @Param("excludedStatuses") List<ReservationStatus> excludedStatuses);
    
    /**
     * Find reservations within a date range
     */
    @Query("SELECT r FROM Reservation r WHERE r.reservationDate BETWEEN :startDate AND :endDate")
    List<Reservation> findByDateRange(
            @Param("startDate") LocalDate startDate,
            @Param("endDate") LocalDate endDate);
    
    /**
     * Find upcoming reservations for a customer
     */
    @Query("SELECT r FROM Reservation r WHERE r.customer.id = :customerId " +
           "AND (r.reservationDate > :today OR (r.reservationDate = :today AND r.reservationTime > :now)) " +
           "AND r.status IN (:activeStatuses)")
    List<Reservation> findUpcomingCustomerReservations(
            @Param("customerId") Long customerId,
            @Param("today") LocalDate today,
            @Param("now") LocalTime now,
            @Param("activeStatuses") List<ReservationStatus> activeStatuses);
    
    /**
     * Find past reservations for a customer
     */
    @Query("SELECT r FROM Reservation r WHERE r.customer.id = :customerId " +
           "AND (r.reservationDate < :today OR (r.reservationDate = :today AND r.reservationTime < :now))")
    List<Reservation> findPastCustomerReservations(
            @Param("customerId") Long customerId,
            @Param("today") LocalDate today,
            @Param("now") LocalTime now);
    
    /**
     * Find reservations created within a time period
     */
    List<Reservation> findByCreatedAtBetween(LocalDateTime start, LocalDateTime end);
    
    /**
     * Count reservations by status
     */
    long countByStatus(ReservationStatus status);
    
    /**
     * Count reservations by customer
     */
    long countByCustomerId(Long customerId);
    
    /**
     * Count reservations by restaurant
     */
    @Query("SELECT COUNT(r) FROM Reservation r JOIN r.table t WHERE t.restaurant.id = :restaurantId")
    long countByRestaurantId(@Param("restaurantId") Long restaurantId);
    
    /**
     * Find duplicate reservations (same customer, table, date, time)
     * Used for additional validation
     */
    @Query("SELECT r FROM Reservation r WHERE r.customer.id = :customerId " +
           "AND r.table.id = :tableId " +
           "AND r.reservationDate = :date " +
           "AND r.reservationTime = :time")
    Optional<Reservation> findDuplicateReservation(
            @Param("customerId") Long customerId,
            @Param("tableId") Long tableId,
            @Param("date") LocalDate date,
            @Param("time") LocalTime time);
    
    /**
     * Delete all reservations for a customer
     */
    void deleteByCustomerId(Long customerId);
    
    /**
     * Delete all reservations for a table
     */
    void deleteByTableId(Long tableId);
}