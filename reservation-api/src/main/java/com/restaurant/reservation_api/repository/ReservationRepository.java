package com.restaurant.reservation_api.repository;

import com.restaurant.reservation_api.model.Reservation;
import com.restaurant.reservation_api.model.ReservationStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import java.time.LocalDateTime;
import java.util.List;

/**
 * Repository interface for Reservation entity
 * Provides CRUD operations and custom query methods for reservations
 */
@Repository
public interface ReservationRepository extends JpaRepository<Reservation, Long> {
        /**
         * Find all reservations for a specific customer
         * 
         * @param customerId the customer ID
         * @return list of reservations for the customer
         */
        List<Reservation> findByCustomerId(Long customerId);

        /**
         * Find all reservations for a specific table
         * 
         * @param tableId the table ID
         * @return list of reservations for the table
         */
        List<Reservation> findByTableId(Long tableId);

        /**
         * Find all active reservations for a table
         * (PENDING or CONFIRMED status)
         * 
         * @param tableId the table ID
         * @return list of active reservations
         */
        @Query("SELECT r FROM Reservation r WHERE r.table.id = :tableId " +
                        "AND (r.status = 'PENDING' OR r.status = 'CONFIRMED')")
        List<Reservation> findActiveReservationsByTableId(@Param("tableId") Long tableId);

        /**
         * Find reservations that conflict with a given time slot
         * (same table, overlapping time)
         * 
         * @param tableId   the table ID
         * @param startTime the reservation start time
         * @param endTime   the reservation end time
         * @return list of conflicting reservations
         */
        @Query("SELECT r FROM Reservation r WHERE r.table.id = :tableId " +
                        "AND (r.status = 'PENDING' OR r.status = 'CONFIRMED') " +
                        "AND r.reservationDateTime < :endTime " +
                        "AND r.reservationDateTime > :adjustedStartTime")
        List<Reservation> findConflictingReservations(@Param("tableId") Long tableId,
                        @Param("startTime") LocalDateTime startTime,
                        @Param("endTime") LocalDateTime endTime);

        /**
         * Find if there is a reservation ending after the given start time
         * on the same table (alternative check for conflicts)
         */
        @Query("SELECT r FROM Reservation r WHERE r.table.id = :tableId " +
                        "AND (r.status = 'PENDING' OR r.status = 'CONFIRMED')")
        List<Reservation> findReservationsByTableIdActive(@Param("tableId") Long tableId);

        /**
         * Find all reservations for a specific customer by status
         * 
         * @param customerId the customer ID
         * @param status     the reservation status
         * @return list of reservations with the specified status
         */
        List<Reservation> findByCustomerIdAndStatus(Long customerId, ReservationStatus status);
}
