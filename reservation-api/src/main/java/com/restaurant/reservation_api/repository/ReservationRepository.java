package com.restaurant.reservation_api.repository;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.restaurant.reservation_api.model.ReservationModel;
import com.restaurant.reservation_api.model.ReservationModel.ReservationStatus;

@Repository
public interface ReservationRepository extends JpaRepository<ReservationModel, Long> {

    List<ReservationModel> findByDate(LocalDate date);

    List<ReservationModel> findByTimeSegment(LocalTime timeSegment);

    List<ReservationModel> findByDinnerCount(Integer guestCount);

    List<ReservationModel> findByStatus(ReservationStatus status);

    List<ReservationModel> findBytableIdAndReserveDate(Long tableId, LocalDate reserveDate);

    List<ReservationModel> findByCustomerIdOrderByReservationDateDesc(Long customerId);
}