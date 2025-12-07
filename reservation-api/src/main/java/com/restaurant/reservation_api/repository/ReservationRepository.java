package com.restaurant.reservation_api.repository;

import com.restaurant.reservation_api.model.Reservation;
import com.restaurant.reservation_api.model.enums.ReservationStatus;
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
    
    List<Reservation> findByRestaurantId(Long restaurantId);
    
    List<Reservation> findByCustomerIdAndStatus(Long customerId, ReservationStatus status);
    
    List<Reservation> findByRestaurantIdAndDate(Long restaurantId, LocalDate date);
    
    Optional<Reservation> findByIdAndCustomerId(Long id, Long customerId);
    
    @Query("SELECT r FROM Reservation r WHERE " +
           "r.table.id = :tableId AND " +
           "r.date = :date AND " +
           "r.status NOT IN (:excludedStatuses) AND " +
           "((r.time <= :endTime AND FUNCTION('TIMEADD', 'HOUR', 2, r.time) > :startTime) OR " +
           "(r.time >= :startTime AND r.time < :endTime))")
    List<Reservation> findConflictingReservations(
            @Param("tableId") Long tableId,
            @Param("date") LocalDate date,
            @Param("startTime") LocalTime startTime,
            @Param("endTime") LocalTime endTime,
            @Param("excludedStatuses") List<ReservationStatus> excludedStatuses);
    
    @Query("SELECT r FROM Reservation r WHERE " +
           "r.table.id = :tableId AND " +
           "r.date = :date AND " +
           "r.time = :time AND " +
           "r.status NOT IN (:excludedStatuses)")
    List<Reservation> findByTableIdAndDateTime(
            @Param("tableId") Long tableId,
            @Param("date") LocalDate date,
            @Param("time") LocalTime time,
            @Param("excludedStatuses") List<ReservationStatus> excludedStatuses);
    
    @Query("SELECT COUNT(r) > 0 FROM Reservation r WHERE " +
           "r.customer.id = :customerId AND " +
           "r.date = :date AND " +
           "r.time = :time AND " +
           "r.status NOT IN (:excludedStatuses)")
    boolean existsByCustomerIdAndDateTime(
            @Param("customerId") Long customerId,
            @Param("date") LocalDate date,
            @Param("time") LocalTime time,
            @Param("excludedStatuses") List<ReservationStatus> excludedStatuses);
}