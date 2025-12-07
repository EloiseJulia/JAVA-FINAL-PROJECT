package com.resturant.reservation_api.repository;

import com.resturant.reservation_api.model.Reservation;
import com.resturant.reservation_api.model.enums.ReservationStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface ReservationRepository extends JpaRepository<Reservation, Long> {
    
    // Find conflicting reservations
    @Query("SELECT r FROM Reservation r " +
           "WHERE r.table.id = :tableId " +
           "AND r.reservationTime < :endTime " +
           "AND FUNCTION('TIMESTAMPADD', HOUR, 2, r.reservationTime) > :startTime " +
           "AND r.status IN ('PENDING', 'CONFIRMED')")
    List<Reservation> findConflictingReservations(
        @Param("tableId") Long tableId,
        @Param("startTime") LocalDateTime startTime,
        @Param("endTime") LocalDateTime endTime
    );
    
    // Find all reservations by customer ID
    List<Reservation> findByCustomerId(Long customerId);
    
    // Find reservations by customer ID and status
    List<Reservation> findByCustomerIdAndStatus(Long customerId, ReservationStatus status);
    
    // Find all reservations by restaurant ID
    List<Reservation> findByRestaurantId(Long restaurantId);
    
    // Find reservations by restaurant ID and status
    List<Reservation> findByRestaurantIdAndStatus(Long restaurantId, ReservationStatus status);
    
    // Find all reservations by table ID
    List<Reservation> findByTableId(Long tableId);
    
    // Find reservations by status
    List<Reservation> findByStatus(ReservationStatus status);
    
    // Find all restaurant reservations for a specific date
    @Query("SELECT r FROM Reservation r " +
           "WHERE r.restaurant.id = :restaurantId " +
           "AND FUNCTION('DATE', r.reservationTime) = :date " +
           "ORDER BY r.reservationTime ASC")
    List<Reservation> findByRestaurantIdAndDate(
        @Param("restaurantId") Long restaurantId,
        @Param("date") LocalDate date
    );
    
    // Find restaurant reservations within a time range
    @Query("SELECT r FROM Reservation r " +
           "WHERE r.restaurant.id = :restaurantId " +
           "AND r.reservationTime BETWEEN :startTime AND :endTime " +
           "ORDER BY r.reservationTime ASC")
    List<Reservation> findByRestaurantIdAndTimeRange(
        @Param("restaurantId") Long restaurantId,
        @Param("startTime") LocalDateTime startTime,
        @Param("endTime") LocalDateTime endTime
    );
    
    // Find customer reservations for a specific date
    @Query("SELECT r FROM Reservation r " +
           "WHERE r.customer.id = :customerId " +
           "AND FUNCTION('DATE', r.reservationTime) = :date")
    List<Reservation> findByCustomerIdAndDate(
        @Param("customerId") Long customerId,
        @Param("date") LocalDate date
    );
    
    // Find customer's active reservations (pending or confirmed)
    @Query("SELECT r FROM Reservation r " +
           "WHERE r.customer.id = :customerId " +
           "AND r.status IN ('PENDING', 'CONFIRMED') " +
           "ORDER BY r.reservationTime ASC")
    List<Reservation> findActiveReservationsByCustomerId(@Param("customerId") Long customerId);
    
    // Find upcoming reservations (within next 24 hours)
    @Query("SELECT r FROM Reservation r " +
           "WHERE r.status = 'CONFIRMED' " +
           "AND r.reservationTime BETWEEN :now AND :tomorrow " +
           "ORDER BY r.reservationTime ASC")
    List<Reservation> findUpcomingReservations(
        @Param("now") LocalDateTime now,
        @Param("tomorrow") LocalDateTime tomorrow
    );
    
    // Find expired pending reservations (created more than 1 hour ago still PENDING)
    @Query("SELECT r FROM Reservation r " +
           "WHERE r.status = 'PENDING' " +
           "AND r.createdAt < :cutoffTime")
    List<Reservation> findExpiredPendingReservations(@Param("cutoffTime") LocalDateTime cutoffTime);
    
    // Find reservations to mark as NO_SHOW (30 minutes past reservation time still CONFIRMED)
    @Query("SELECT r FROM Reservation r " +
           "WHERE r.status = 'CONFIRMED' " +
           "AND r.reservationTime < :cutoffTime")
    List<Reservation> findReservationsToMarkAsNoShow(@Param("cutoffTime") LocalDateTime cutoffTime);
    
    // Count active reservations for restaurant on a specific date
    @Query("SELECT COUNT(r) FROM Reservation r " +
           "WHERE r.restaurant.id = :restaurantId " +
           "AND FUNCTION('DATE', r.reservationTime) = :date " +
           "AND r.status IN ('PENDING', 'CONFIRMED')")
    long countActiveReservationsByRestaurantAndDate(
        @Param("restaurantId") Long restaurantId,
        @Param("date") LocalDate date
    );
    
    // Count total reservations by customer
    long countByCustomerId(Long customerId);
    
    // Count customer reservations by specific status
    long countByCustomerIdAndStatus(Long customerId, ReservationStatus status);
    
    // Check if customer has reservation in time range
    @Query("SELECT CASE WHEN COUNT(r) > 0 THEN true ELSE false END " +
           "FROM Reservation r " +
           "WHERE r.customer.id = :customerId " +
           "AND r.reservationTime < :endTime " +
           "AND FUNCTION('TIMESTAMPADD', HOUR, 2, r.reservationTime) > :startTime " +
           "AND r.status IN ('PENDING', 'CONFIRMED')")
    boolean hasCustomerReservationInTimeRange(
        @Param("customerId") Long customerId,
        @Param("startTime") LocalDateTime startTime,
        @Param("endTime") LocalDateTime endTime
    );
}
