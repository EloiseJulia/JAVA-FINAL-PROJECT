package com.restaurant.reservationapi.repository;

import com.restaurant.reservationapi.model.Reservation;
import com.restaurant.reservationapi.model.ReservationStatus;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

public interface ReservationRepository extends JpaRepository<Reservation, Long> {

    List<Reservation> findByTableIdAndDate(Long tableId, LocalDate date);

    List<Reservation> findByCustomerId(Long customerId);

    List<Reservation> findByStatus(ReservationStatus status);

    boolean existsByTableIdAndDateAndTime(Long tableId, LocalDate date, LocalTime time);
}
