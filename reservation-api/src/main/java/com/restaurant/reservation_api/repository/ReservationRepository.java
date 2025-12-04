package com.restaurant.repository;

import com.restaurant.model.Reservation;
import com.restaurant.model.ReservationStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import java.time.LocalDate;
import java.util.Optional;

public interface ReservationRepository extends JpaRepository<Reservation, Long> {

    Optional<Reservation> findByTableIdAndReservationDateAndTimeSlotAndStatusIn(
            Long tableId,
            LocalDate date,
            int timeSlot,
            java.util.List<ReservationStatus> statuses);
}