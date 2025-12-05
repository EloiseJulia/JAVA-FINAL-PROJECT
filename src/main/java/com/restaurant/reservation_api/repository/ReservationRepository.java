package com.restaurant.reservation_api.repository;

import com.restaurant.reservation_api.entity.Reservation;
import com.restaurant.reservation_api.entity.ReservationStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface ReservationRepository extends JpaRepository<Reservation, Long> {
    
    List<Reservation> findByCustomerId(Long customerId);
    
    @Query("SELECT r FROM Reservation r WHERE r.table.id = :tableId " +
           "AND r.status IN :statuses " +
           "AND r.reservationDateTime = :reservationDateTime")
    List<Reservation> findConflictingReservations(@Param("tableId") Long tableId,
                                                  @Param("statuses") List<ReservationStatus> statuses,
                                                  @Param("reservationDateTime") LocalDateTime reservationDateTime);
    
    @Query("SELECT r FROM Reservation r WHERE r.table.restaurant.id = :restaurantId " +
           "AND DATE(r.reservationDateTime) = DATE(:date)")
    List<Reservation> findByRestaurantIdAndDate(@Param("restaurantId") Long restaurantId,
                                                @Param("date") LocalDateTime date);
}

