package com.restaurant.reservation.repository;

import com.restaurant.reservation.model.Reservation;
import com.restaurant.reservation.model.ReservationStatus;
import java.time.LocalDate;
import java.util.List;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.repository.query.Param;

public interface ReservationRepository extends JpaRepository<Reservation, Long> {

    List<Reservation> findByCustomerIdOrderByReservationDateDesc(Long customerId);

    List<Reservation> findByRestaurantTableIdAndReservationDate(Long tableId, LocalDate reservationDate);

    List<Reservation> findByRestaurantTableIdAndReservationDateAndStatusIn(Long tableId,
                                                                           LocalDate reservationDate,
                                                                           List<ReservationStatus> statuses);

    @Query("""
        SELECT r FROM Reservation r
        WHERE (:customerId IS NULL OR r.customer.id = :customerId)
          AND (:status IS NULL OR r.status = :status)
          AND (:reservationDate IS NULL OR r.reservationDate = :reservationDate)
        """)
    List<Reservation> findByFilters(@Param("customerId") Long customerId,
                                    @Param("status") ReservationStatus status,
                                    @Param("reservationDate") LocalDate reservationDate);
}
