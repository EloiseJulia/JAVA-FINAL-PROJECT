package com.restaurant.reservation_api.repository;

import java.time.LocalDateTime;
import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.restaurant.reservation_api.enums.ReservationStatus;
import com.restaurant.reservation_api.model.Reservation;

@Repository
public interface ReservationRepository extends JpaRepository<Reservation, Long> {
    List<Reservation> findByCustomerId(Long customerId);

    List<Reservation> findByTableIdAndReservationTimeBetweenAndStatusNot(
            Long tableId,
            LocalDateTime start,
            LocalDateTime end,
            ReservationStatus status);
}
