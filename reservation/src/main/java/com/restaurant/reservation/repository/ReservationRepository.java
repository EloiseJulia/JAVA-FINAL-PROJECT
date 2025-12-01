package com.restaurant.reservation.repository;

import com.restaurant.reservation.model.Reservation;
import com.restaurant.reservation.model.ReservationStatus;
import java.time.LocalDate;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ReservationRepository extends JpaRepository<Reservation, Long> {

    List<Reservation> findByCustomerIdOrderByReservationDateDesc(Long customerId);

    List<Reservation> findByRestaurantTableIdAndReservationDate(Long tableId, LocalDate reservationDate);

    List<Reservation> findByRestaurantTableIdAndReservationDateAndStatusIn(Long tableId,
                                                                           LocalDate reservationDate,
                                                                           List<ReservationStatus> statuses);
}
