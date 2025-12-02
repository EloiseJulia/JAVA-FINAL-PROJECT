package com.restaurant.reservation.repository;

import com.restaurant.reservation.entity.Reservation;
import com.restaurant.reservation.entity.ReservationStatus;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

public interface ReservationRepository extends JpaRepository<Reservation, Long> {

        /**
         * 核心业务规则查询：检查指定时间、指定桌位是否有未取消的预订。
         * 业务规则：No double-booking (same table, same time)
         */
        boolean existsByTableIdAndReservationDateAndReservationTimeAndStatusNot(
                        Long tableId,
                        LocalDate date,
                        LocalTime time,
                        ReservationStatus status // 排除 CANCELLED
        );

        /**
         * 查询顾客的历史预订 (用于 CustomerController)
         */
        List<Reservation> findByCustomerIdOrderByReservationDateDesc(Long customerId);

        /**
         * 【修正和新增】用于可用性检查：查找特定餐厅、特定日期下所有非 CANCELLED 的预订。
         * 路径：Reservation -> Table -> Restaurant
         */
        List<Reservation> findByTableRestaurantIdAndReservationDateAndStatusNot(
                        Long restaurantId,
                        LocalDate reservationDate,
                        ReservationStatus status);
}