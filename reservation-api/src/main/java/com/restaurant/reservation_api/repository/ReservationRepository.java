package com.restaurant.reservation_api.repository;

import com.restaurant.reservation_api.model.Reservation;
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

    List<Reservation> findByCustomerIdOrderByReservationDateDesc(Long customerId);

    List<Reservation> findByTableIdAndReservationDate(Long tableId, LocalDate date);

    @Query("SELECT r FROM Reservation r WHERE r.table.id = :tableId " +
            "AND r.reservationDate = :date AND r.status IN ('PENDING', 'CONFIRMED')")
    List<Reservation> findActiveReservationsForTable(
            @Param("tableId") Long tableId,
            @Param("date") LocalDate date);

    @Query("SELECT r FROM Reservation r WHERE r.table.id = :tableId " +
            "AND r.reservationDate = :date AND r.reservationTime = :time " +
            "AND r.status IN ('PENDING', 'CONFIRMED')")
    Optional<Reservation> findExistingReservation(
            @Param("tableId") Long tableId,
            @Param("date") LocalDate date,
            @Param("time") LocalTime time);

    @Query("SELECT r FROM Reservation r WHERE r.table.restaurant.id = :restaurantId " +
            "AND r.reservationDate = :date AND r.status IN ('PENDING', 'CONFIRMED')")
    List<Reservation> findActiveReservationsForRestaurant(
            @Param("restaurantId") Long restaurantId,
            @Param("date") LocalDate date);

    @Query("SELECT COUNT(r) > 0 FROM Reservation r " +
            "WHERE r.customer.id = :customerId " +
            "AND r.table.restaurant.id = :restaurantId " +
            "AND r.status = 'COMPLETED' " +
            "AND r.reservationDate <= CURRENT_DATE")
    boolean existsCompletedReservation(@Param("customerId") Long customerId,
            @Param("restaurantId") Long restaurantId);

    @Query("SELECT r FROM Reservation r WHERE r.status = :status " +
            "AND r.reservationDate < CURRENT_DATE")
    List<Reservation> findReservationsWithStatusBeforeToday(
            @Param("status") String status);
}