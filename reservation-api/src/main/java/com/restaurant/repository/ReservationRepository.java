package com.restaurant.repository;

import com.restaurant.model.Reservation;
import com.restaurant.model.ReservationStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;

@Repository
public interface ReservationRepository extends JpaRepository<Reservation, Long> {
    
    List<Reservation> findByCustomerId(Long customerId);
    
    List<Reservation> findByTableId(Long tableId);
    
    List<Reservation> findByTableIdAndReservationDate(Long tableId, LocalDate date);
    
    /**
     * Find active reservations (not cancelled) for a table on a specific date.
     * Used for conflict checking in Service layer.
     * 
     * @param tableId Table ID
     * @param date Reservation date
     * @param cancelledStatus Status to exclude (CANCELLED)
     * @return List of active reservations
     */
    @Query("SELECT r FROM Reservation r " +
           "WHERE r.table.id = :tableId " +
           "AND r.reservationDate = :date " +
           "AND r.status != :cancelledStatus")
    List<Reservation> findActiveReservationsByTableAndDate(
            @Param("tableId") Long tableId,
            @Param("date") LocalDate date,
            @Param("cancelledStatus") ReservationStatus cancelledStatus);
}

