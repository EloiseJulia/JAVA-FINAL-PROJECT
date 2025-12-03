package com.restaurant.reservation_api.repository;

import java.time.LocalDate;
import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.restaurant.reservation_api.model.Reservation;

public interface ReservationRepository extends JpaRepository<Reservation, Long> {

    List<Reservation> findByReservationDateAndTableId(LocalDate date, Long tableId);
    
    List<Reservation> findByReservationDate(LocalDate date);
    
    @Query("SELECT r FROM Reservation r WHERE r.reservationDate = :date AND r.table.restaurant.id = :restaurantId")
    List<Reservation> findByReservationDateAndRestaurantId(@Param("date") LocalDate date, @Param("restaurantId") Long restaurantId);
}