package com.restaurant.repository;

import com.restaurant.model.Reservation;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface ReservationRepository extends JpaRepository<Reservation, Long> {

    List<Reservation> findByCustomerId(Long customerId);

    List<Reservation> findByRestaurantId(Long restaurantId);

    List<Reservation> findByTableId(Long tableId);

    List<Reservation> findByReservationDateTimeBetween(LocalDateTime start, LocalDateTime end);

    @Query("SELECT COUNT(r) FROM Reservation r WHERE r.table.id = :tableId AND " +
            "r.status NOT IN ('CANCELLED') AND " +
            "((r.reservationDateTime <= :endTime AND r.reservationDateTime >= :startTime) OR " +
            "(r.reservationDateTime >= :startTime AND r.reservationDateTime < :endTime))")
    int countConflictingReservations(@Param("tableId") Long tableId,
            @Param("startTime") LocalDateTime startTime,
            @Param("endTime") LocalDateTime endTime);

    @Query("SELECT r FROM Reservation r WHERE r.restaurant.id = :restaurantId AND " +
            "r.reservationDateTime BETWEEN :startTime AND :endTime AND " +
            "r.status NOT IN ('CANCELLED')")
    List<Reservation> findActiveReservationsByRestaurantAndTimeRange(
            @Param("restaurantId") Long restaurantId,
            @Param("startTime") LocalDateTime startTime,
            @Param("endTime") LocalDateTime endTime);

    @Query("SELECT r FROM Reservation r WHERE r.customer.id = :customerId AND " +
            "r.reservationDateTime >= :fromDate AND r.status NOT IN ('CANCELLED')")
    List<Reservation> findUpcomingReservationsByCustomer(
            @Param("customerId") Long customerId,
            @Param("fromDate") LocalDateTime fromDate);
}
