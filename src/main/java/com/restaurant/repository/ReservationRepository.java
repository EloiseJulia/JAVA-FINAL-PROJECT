package com.restaurant.repository;

import com.restaurant.model.entity.Reservation;
import com.restaurant.model.enums.ReservationStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

@Repository
public interface ReservationRepository extends JpaRepository<Reservation, Long> {
    List<Reservation> findByUserId(Long userId);

    List<Reservation> findByTableId(Long tableId);

    List<Reservation> findByTableRestaurantId(Long restaurantId);

    List<Reservation> findByStatus(ReservationStatus status);

    List<Reservation> findByUserIdAndStatusNotOrderByReservationDateDescStartTimeDesc(Long userId,
            ReservationStatus status);

    List<Reservation> findByTableRestaurantIdAndReservationDateAndStatusNot(Long restaurantId, LocalDate date,
            ReservationStatus status);

    List<Reservation> findByTableIdAndReservationDateAndStatusNot(Long tableId, LocalDate date,
            ReservationStatus status);

    boolean existsByTableIdAndReservationDateAndStartTimeLessThanAndEndTimeGreaterThanAndStatusNot(
            Long tableId, LocalDate reservationDate, LocalTime endTime, LocalTime startTime, ReservationStatus status);
}