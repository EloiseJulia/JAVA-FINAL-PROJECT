package com.restaurant.reservation_api.repository;

import com.restaurant.reservation_api.model.DiningTable;
import com.restaurant.reservation_api.model.Reservation;
import com.restaurant.reservation_api.model.ReservationStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public interface ReservationRepository extends JpaRepository<Reservation, Long> {
    
    @Query("SELECT COUNT(r) > 0 FROM Reservation r " +
           "WHERE r.table = :table " +
           "AND r.date = :date " +
           "AND r.timeSlot.id = :timeSlotId")
    boolean existsByTableAndDateAndTimeSlotId(
        @Param("table") DiningTable table,
        @Param("date") LocalDate date,
        @Param("timeSlotId") Long timeSlotId
    );
    
    List<Reservation> findByCustomerId(Long customerId);
    List<Reservation> findByRestaurantIdAndDate(Long restaurantId, LocalDate date);
    Optional<Reservation> findByReservationCode(String reservationCode);
    List<Reservation> findByStatus(ReservationStatus status);
}