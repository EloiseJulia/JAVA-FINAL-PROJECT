package com.restaurant.reservation_api.repository;

import com.restaurant.reservation_api.model.entity.Reservation;
import com.restaurant.reservation_api.model.enums.ReservationStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

@Repository
public interface ReservationRepository extends JpaRepository<Reservation, Long> {

        List<Reservation> findByCustomerId(Long customerId);

        boolean existsByTableIdAndReservationDateAndReservationTimeAndStatusNot(
                        Long tableId,
                        LocalDate reservationDate,
                        LocalTime reservationTime,
                        ReservationStatus status);
}