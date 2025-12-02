package com.restaurant.repository;

import com.restaurant.model.entity.Reservation;
import com.restaurant.model.entity.ReservationStatus;
import com.restaurant.model.entity.RestaurantTable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;
import java.util.Optional;

@Repository
public interface ReservationRepository extends JpaRepository<Reservation, Long> {

        /**
         * 根据顾客ID查找所有预订
         */
        List<Reservation> findByCustomerId(Long customerId);

        /**
         * 根据顾客ID和状态查找预订
         */
        List<Reservation> findByCustomerIdAndStatus(Long customerId, ReservationStatus status);

        /**
         * 根据餐桌ID查找所有预订
         */
        List<Reservation> findByTableId(Long tableId);

        /**
         * 根据状态查找预订
         */
        List<Reservation> findByStatus(ReservationStatus status);

        /**
         * 查找特定日期和时间的预订
         */
        List<Reservation> findByReservationDateAndReservationTime(LocalDate date, LocalTime time);

        /**
         * 查找特定餐桌在特定日期的预订
         */
        List<Reservation> findByTableAndReservationDate(RestaurantTable table, LocalDate date);

        /**
         * 检查是否存在时间冲突的预订
         */
        @Query("SELECT COUNT(r) > 0 FROM Reservation r WHERE " +
                        "r.table.id = :tableId AND " +
                        "r.reservationDate = :date AND " +
                        "r.reservationTime = :time AND " +
                        "r.status IN (com.restaurant.model.entity.ReservationStatus.PENDING, " +
                        "com.restaurant.model.entity.ReservationStatus.CONFIRMED)")
        boolean existsConflictingReservation(@Param("tableId") Long tableId,
                        @Param("date") LocalDate date,
                        @Param("time") LocalTime time);

        /**
         * 查找特定餐桌在特定日期和时间段的冲突预订
         */
        @Query("SELECT r FROM Reservation r WHERE " +
                        "r.table.id = :tableId AND " +
                        "r.reservationDate = :date AND " +
                        "r.reservationTime = :time AND " +
                        "r.status IN (com.restaurant.model.entity.ReservationStatus.PENDING, " +
                        "com.restaurant.model.entity.ReservationStatus.CONFIRMED)")
        List<Reservation> findConflictingReservations(@Param("tableId") Long tableId,
                        @Param("date") LocalDate date,
                        @Param("time") LocalTime time);

        /**
         * 查找餐厅在特定日期所有活跃的预订
         */
        @Query("SELECT r FROM Reservation r WHERE " +
                        "r.table.restaurant.id = :restaurantId AND " +
                        "r.reservationDate = :date AND " +
                        "r.status IN (com.restaurant.model.entity.ReservationStatus.PENDING, " +
                        "com.restaurant.model.entity.ReservationStatus.CONFIRMED)")
        List<Reservation> findActiveReservationsByRestaurantAndDate(@Param("restaurantId") Long restaurantId,
                        @Param("date") LocalDate date);

        /**
         * 获取顾客的预订历史（按日期倒序）
         */
        @Query("SELECT r FROM Reservation r WHERE r.customer.id = :customerId ORDER BY r.reservationDate DESC, r.reservationTime DESC")
        List<Reservation> findReservationHistoryByCustomerId(@Param("customerId") Long customerId);

        /**
         * 查找需要自动确认的待处理预订（例如：创建后30分钟）
         */
        @Query("SELECT r FROM Reservation r WHERE r.status = com.restaurant.model.entity.ReservationStatus.PENDING AND r.createdAt < :thresholdTime")
        List<Reservation> findPendingReservationsOlderThan(
                        @Param("thresholdTime") java.time.LocalDateTime thresholdTime);

        /**
         * 统计特定餐桌在特定日期的预订数量
         */
        @Query("SELECT COUNT(r) FROM Reservation r WHERE " +
                        "r.table.id = :tableId AND " +
                        "r.reservationDate = :date AND " +
                        "r.status IN (com.restaurant.model.entity.ReservationStatus.PENDING, " +
                        "com.restaurant.model.entity.ReservationStatus.CONFIRMED)")
        long countReservationsByTableAndDate(@Param("tableId") Long tableId,
                        @Param("date") LocalDate date);
}
