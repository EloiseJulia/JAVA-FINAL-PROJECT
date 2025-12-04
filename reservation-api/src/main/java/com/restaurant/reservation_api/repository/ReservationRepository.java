package com.restaurant.reservation_api.repository;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.restaurant.reservation_api.model.Reservation;
import com.restaurant.reservation_api.model.enums.ReservationStatus;

@Repository
public interface ReservationRepository extends JpaRepository<Reservation, Long> {
    
    List<Reservation> findByCustomerId(Long customerId);
    
    List<Reservation> findByTableIdAndReservationDate(Long tableId, LocalDate date);
    
    @Query("SELECT r FROM Reservation r WHERE r.table.id = :tableId " +
           "AND r.reservationDate = :date " +
           "AND r.status IN :statuses " +
           "AND ((r.startTime < :endTime AND r.endTime > :startTime))")
    List<Reservation> findConflictingReservations(
            @Param("tableId") Long tableId,
            @Param("date") LocalDate date,
            @Param("startTime") LocalTime startTime,
            @Param("endTime") LocalTime endTime,
            @Param("statuses") List<ReservationStatus> statuses);
    
    @Query("SELECT r FROM Reservation r WHERE r.table.restaurant.id = :restaurantId " +
           "AND r.reservationDate = :date " +
           "AND r.status IN :statuses")
    List<Reservation> findByRestaurantAndDate(
            @Param("restaurantId") Long restaurantId,
            @Param("date") LocalDate date,
            @Param("statuses") List<ReservationStatus> statuses);
    
    @Query("SELECT r FROM Reservation r JOIN FETCH r.customer JOIN FETCH r.table t JOIN FETCH t.restaurant " +
           "WHERE r.customer.id = :customerId ORDER BY r.reservationDate DESC, r.startTime DESC")
    List<Reservation> findCustomerReservationsWithDetails(@Param("customerId") Long customerId);
}