package com.restaurant.reservation_api.repository; 

import com.restaurant.reservation_api.model.entity.Reservation;
import com.restaurant.reservation_api.model.enums.ReservationStatus; 
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface ReservationRepository extends JpaRepository<Reservation, Long> {
    
    @Query("SELECT r FROM Reservation r WHERE r.table.id = :tableId " +
           "AND r.status <> com.restaurant.reservation_api.model.enums.ReservationStatus.CANCELLED " +
           "AND r.status <> com.restaurant.reservation_api.model.enums.ReservationStatus.COMPLETED " +
           "AND r.reservationTime = :startTime")
    List<Reservation> findConflictingReservations(
        @Param("tableId") Long tableId, 
        @Param("startTime") LocalDateTime startTime,
        @Param("endTime") LocalDateTime endTime 
    );

    List<Reservation> findByCustomer_Id(Long customerId);
}