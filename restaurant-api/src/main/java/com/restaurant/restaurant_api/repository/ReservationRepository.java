// src/main/java/com/restaurant/repository/ReservationRepository.java
package com.restaurant.restaurant_api.repository;

import com.restaurant.restaurant_api.model.Reservation;
import com.restaurant.restaurant_api.model.ReservationStatus;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDateTime;
import java.time.LocalDate;
import java.util.List;

public interface ReservationRepository extends JpaRepository<Reservation, Long> {

        @Query("SELECT COUNT(r) > 0 FROM Reservation r " +
                        "WHERE r.table.id = :tableId " +
                        "AND r.reservationTime >= :slotStart " +
                        "AND r.reservationTime < :slotEnd " +
                        "AND r.status != com.restaurant.restaurant_api.model.ReservationStatus.CANCELLED")
        boolean existsByTableAndTimeOverlap(
                        @Param("tableId") Long tableId,
                        @Param("slotStart") LocalDateTime slotStart,
                        @Param("slotEnd") LocalDateTime slotEnd);

        List<Reservation> findByCustomerId(Long customerId);

        @Query("SELECT r FROM Reservation r " +
                        "WHERE r.table.restaurant.id = :restaurant_Id " +
                        "AND DATE(r.reservationTime) = :date " +
                        "AND r.status != com.restaurant.restaurant_api.model.ReservationStatus.CANCELLED")
        List<Reservation> findActiveReservationsByRestaurantAndDate(
                        @Param("restaurantId") Long restaurantId,
                        @Param("date") LocalDate date);

        @Query("SELECT COUNT(r) > 0 FROM Reservation r " +
                        "WHERE r.customer.id = :customerId " +
                        "AND r.table.restaurant.id = :restaurantId " +
                        "AND r.status = :status")
        boolean existsCompletedReservation(
                        @Param("customerId") Long customerId,
                        @Param("restaurantId") Long restaurantId,
                        @Param("status") ReservationStatus status);
}