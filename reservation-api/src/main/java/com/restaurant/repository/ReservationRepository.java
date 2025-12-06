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

@Repository
public interface ReservationRepository extends JpaRepository<Reservation, Long> {

    @Query("SELECT r FROM Reservation r WHERE r.table.id = :tableId " +
           "AND r.reservationDate = :date AND r.timeSlot = :timeSlot " +
           "AND r.status IN :statuses")
    List<Reservation> findConflictingReservations(
            @Param("tableId") Long tableId,
            @Param("date") LocalDate date,
            @Param("timeSlot") LocalTime timeSlot,
            @Param("statuses") List<ReservationStatus> statuses);

    List<Reservation> findByCustomerIdOrderByReservationDateDesc(Long customerId);

    @Query("SELECT r FROM Reservation r WHERE r.table.restaurant.id = :restaurantId " +
           "AND r.reservationDate = :date AND r.status IN :statuses")
    List<Reservation> findByRestaurantAndDate(
            @Param("restaurantId") Long restaurantId,
            @Param("date") LocalDate date,
            @Param("statuses") List<ReservationStatus> statuses);
}
