package com.restaurant.reservation_api.repository;


import com.restaurant.reservation_api.model.Reservation;
import com.restaurant.reservation_api.model.ReservationStatus;
import com.restaurant.reservation_api.model.RestaurantTable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

@Repository
public interface ReservationRepository extends JpaRepository<Reservation, Long> {
    
    List<Reservation> findByCustomerId(Long customerId);
    
    List<Reservation> findByTableAndReservationDateAndReservationTime(
        RestaurantTable table, LocalDate date, LocalTime time);
    
    List<Reservation> findByTableAndReservationDate(RestaurantTable table, LocalDate date);

    
    List<Reservation> findByTableAndReservationDateAndStatusIn(
        RestaurantTable table, LocalDate date, List<ReservationStatus> statuses);
    
    @Query("SELECT r FROM Reservation r WHERE r.table.restaurant.id = :restaurantId " +
           "AND r.reservationDate = :date AND r.reservationTime = :time " +
           "AND r.status IN :statuses")
    List<Reservation> findReservationsByRestaurantDateTimeAndStatus(
        @Param("restaurantId") Long restaurantId,
        @Param("date") LocalDate date,
        @Param("time") LocalTime time,
        @Param("statuses") List<ReservationStatus> statuses);
    
    @Query("SELECT r FROM Reservation r WHERE r.table.restaurant.id = :restaurantId " +
           "AND r.reservationDate = :date " +
           "AND r.status IN :statuses")
    List<Reservation> findReservationsByRestaurantAndDate(
        @Param("restaurantId") Long restaurantId,
        @Param("date") LocalDate date,
        @Param("statuses") List<ReservationStatus> statuses);
}