package com.restaurant.repository;

import java.time.LocalDate;
import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.restaurant.model.Reservation;

@Repository
public interface ReservationRepository extends JpaRepository<Reservation, Long> {
    List<Reservation> findByCustomerId(Long customerId);

    // 移除无效 @Query，改用 Java 过滤
    // 原 @Query for findConflictingReservations 已移除

    List<Reservation> findByTableIdAndDate(Long tableId, LocalDate date);  // 用于 Java 过滤重叠
}