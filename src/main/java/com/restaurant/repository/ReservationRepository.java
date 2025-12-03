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
import java.util.Optional;

@Repository
public interface ReservationRepository extends JpaRepository<Reservation, Long> {
    
    List<Reservation> findByCustomerId(Long customerId);
    
    List<Reservation> findByTableId(Long tableId);
    
    @Query("SELECT r FROM Reservation r WHERE r.table.id = :tableId AND r.reservationDate = :date AND r.status IN :statuses")
    List<Reservation> findByTableAndDateAndStatusIn(
            @Param("tableId") Long tableId, 
            @Param("date") LocalDate date,
            @Param("statuses") List<ReservationStatus> statuses);
    
    @Query("SELECT r FROM Reservation r WHERE r.table.restaurant.id = :restaurantId AND r.reservationDate = :date")
    List<Reservation> findByRestaurantAndDate(@Param("restaurantId") Long restaurantId, @Param("date") LocalDate date);
    
    @Query("SELECT r FROM Reservation r WHERE r.table.id = :tableId AND r.reservationDate = :date AND r.reservationTime = :time AND r.status IN :statuses")
    Optional<Reservation> findByTableDateTimeAndStatusIn(
            @Param("tableId") Long tableId, 
            @Param("date") LocalDate date,
            @Param("time") LocalTime time,
            @Param("statuses") List<ReservationStatus> statuses);
    
    List<Reservation> findByStatus(ReservationStatus status);
    
    @Query("SELECT r FROM Reservation r JOIN FETCH r.customer JOIN FETCH r.table WHERE r.id = :id")
    Optional<Reservation> findByIdWithDetails(@Param("id") Long id);
}
