package com.resturant.reservation_api.repository;

import com.resturant.reservation_api.model.Reservation;
import com.resturant.reservation_api.model.enums.ReservationStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface ReservationRepository extends JpaRepository<Reservation, Long> {
    
    // 查找冲突预订
    @Query("SELECT r FROM Reservation r " +
           "WHERE r.table.id = :tableId " +
           "AND r.reservationTime < :endTime " +
           "AND FUNCTION('TIMESTAMPADD', HOUR, 2, r.reservationTime) > :startTime " +
           "AND r.status IN ('PENDING', 'CONFIRMED')")
    List<Reservation> findConflictingReservations(
        @Param("tableId") Long tableId,
        @Param("startTime") LocalDateTime startTime,
        @Param("endTime") LocalDateTime endTime
    );
    
    // 根据客户ID查找所有预订
    List<Reservation> findByCustomerId(Long customerId);
    
    // 根据客户ID和状态查找预订
    List<Reservation> findByCustomerIdAndStatus(Long customerId, ReservationStatus status);
    
    // 根据餐厅ID查找所有预订
    List<Reservation> findByRestaurantId(Long restaurantId);
    
    // 根据餐厅ID和状态查找预订
    List<Reservation> findByRestaurantIdAndStatus(Long restaurantId, ReservationStatus status);
    
    // 根据餐桌ID查找所有预订
    List<Reservation> findByTableId(Long tableId);
    
    // 根据状态查找预订
    List<Reservation> findByStatus(ReservationStatus status);
    
    // 查找餐厅在指定日期的所有预订
    @Query("SELECT r FROM Reservation r " +
           "WHERE r.restaurant.id = :restaurantId " +
           "AND FUNCTION('DATE', r.reservationTime) = :date " +
           "ORDER BY r.reservationTime ASC")
    List<Reservation> findByRestaurantIdAndDate(
        @Param("restaurantId") Long restaurantId,
        @Param("date") LocalDate date
    );
    
    // 查找餐厅在指定时间范围内的预订
    @Query("SELECT r FROM Reservation r " +
           "WHERE r.restaurant.id = :restaurantId " +
           "AND r.reservationTime BETWEEN :startTime AND :endTime " +
           "ORDER BY r.reservationTime ASC")
    List<Reservation> findByRestaurantIdAndTimeRange(
        @Param("restaurantId") Long restaurantId,
        @Param("startTime") LocalDateTime startTime,
        @Param("endTime") LocalDateTime endTime
    );
    
    // 查找客户在指定日期的预订
    @Query("SELECT r FROM Reservation r " +
           "WHERE r.customer.id = :customerId " +
           "AND FUNCTION('DATE', r.reservationTime) = :date")
    List<Reservation> findByCustomerIdAndDate(
        @Param("customerId") Long customerId,
        @Param("date") LocalDate date
    );
    
    // 查找客户的活跃预订（待确认或已确认）
    @Query("SELECT r FROM Reservation r " +
           "WHERE r.customer.id = :customerId " +
           "AND r.status IN ('PENDING', 'CONFIRMED') " +
           "ORDER BY r.reservationTime ASC")
    List<Reservation> findActiveReservationsByCustomerId(@Param("customerId") Long customerId);
    
    // 查找即将到来的预订（未来24小时内）
    @Query("SELECT r FROM Reservation r " +
           "WHERE r.status = 'CONFIRMED' " +
           "AND r.reservationTime BETWEEN :now AND :tomorrow " +
           "ORDER BY r.reservationTime ASC")
    List<Reservation> findUpcomingReservations(
        @Param("now") LocalDateTime now,
        @Param("tomorrow") LocalDateTime tomorrow
    );
    
    // 查找过期未确认的预订（创建超过1小时仍为PENDING）
    @Query("SELECT r FROM Reservation r " +
           "WHERE r.status = 'PENDING' " +
           "AND r.createdAt < :cutoffTime")
    List<Reservation> findExpiredPendingReservations(@Param("cutoffTime") LocalDateTime cutoffTime);
    
    // 查找应该标记为NO_SHOW的预订（预订时间已过30分钟仍为CONFIRMED）
    @Query("SELECT r FROM Reservation r " +
           "WHERE r.status = 'CONFIRMED' " +
           "AND r.reservationTime < :cutoffTime")
    List<Reservation> findReservationsToMarkAsNoShow(@Param("cutoffTime") LocalDateTime cutoffTime);
    
    // 统计餐厅指定日期的预订数量
    @Query("SELECT COUNT(r) FROM Reservation r " +
           "WHERE r.restaurant.id = :restaurantId " +
           "AND FUNCTION('DATE', r.reservationTime) = :date " +
           "AND r.status IN ('PENDING', 'CONFIRMED')")
    long countActiveReservationsByRestaurantAndDate(
        @Param("restaurantId") Long restaurantId,
        @Param("date") LocalDate date
    );
    
    // 统计客户的总预订次数
    long countByCustomerId(Long customerId);
    
    // 统计客户指定状态的预订次数
    long countByCustomerIdAndStatus(Long customerId, ReservationStatus status);
    
    // 检查客户是否在指定时间段有预订
    @Query("SELECT CASE WHEN COUNT(r) > 0 THEN true ELSE false END " +
           "FROM Reservation r " +
           "WHERE r.customer.id = :customerId " +
           "AND r.reservationTime < :endTime " +
           "AND FUNCTION('TIMESTAMPADD', HOUR, 2, r.reservationTime) > :startTime " +
           "AND r.status IN ('PENDING', 'CONFIRMED')")
    boolean hasCustomerReservationInTimeRange(
        @Param("customerId") Long customerId,
        @Param("startTime") LocalDateTime startTime,
        @Param("endTime") LocalDateTime endTime
    );
}
