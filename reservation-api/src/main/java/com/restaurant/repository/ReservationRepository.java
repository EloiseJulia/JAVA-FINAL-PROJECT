// repository/ReservationRepository.java
package com.restaurant.repository;

import com.restaurant.model.Reservation;
import com.restaurant.model.ReservationStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface ReservationRepository extends JpaRepository<Reservation, Long> {
    
    // 根据客户ID查找预定
    List<Reservation> findByCustomerId(Long customerId);
    
    // 根据客户ID和状态查找预定
    List<Reservation> findByCustomerIdAndStatus(Long customerId, ReservationStatus status);
    
    // 根据桌子ID查找预定
    List<Reservation> findByTableId(Long tableId);
    
    // 根据餐厅ID查找预定
    @Query("SELECT r FROM Reservation r " +
           "WHERE r.table.restaurant.id = :restaurantId")
    List<Reservation> findByRestaurantId(@Param("restaurantId") Long restaurantId);
    
    // 根据状态查找预定
    List<Reservation> findByStatus(ReservationStatus status);
    
    // 查找某个时间段内的预定
    List<Reservation> findByReservationTimeBetween(LocalDateTime start, LocalDateTime end);
    
    // 查找某个桌子的某个时间段内的预定（用于冲突检查）
    @Query("SELECT r FROM Reservation r " +
           "WHERE r.table.id = :tableId " +
           "AND r.reservationTime BETWEEN :startTime AND :endTime " +
           "AND r.status IN ('PENDING', 'CONFIRMED')")
    List<Reservation> findConflictingReservations(
            @Param("tableId") Long tableId,
            @Param("startTime") LocalDateTime startTime,
            @Param("endTime") LocalDateTime endTime);
    
    // 查找某个桌子的未来预定
    List<Reservation> findByTableIdAndReservationTimeAfterAndStatusIn(
            Long tableId, 
            LocalDateTime dateTime, 
            List<ReservationStatus> statuses);
    
    // 统计某个客户的预定数量
    long countByCustomerId(Long customerId);
    
    // 统计某个餐厅的预定数量
    @Query("SELECT COUNT(r) FROM Reservation r " +
           "WHERE r.table.restaurant.id = :restaurantId")
    long countByRestaurantId(@Param("restaurantId") Long restaurantId);
    
    // 查找需要确认的预定（例如：预定时间在24小时内但状态还是PENDING）
    @Query("SELECT r FROM Reservation r " +
           "WHERE r.status = 'PENDING' " +
           "AND r.reservationTime BETWEEN :now AND :futureTime")
    List<Reservation> findPendingReservationsNeedingConfirmation(
            @Param("now") LocalDateTime now,
            @Param("futureTime") LocalDateTime futureTime);
    
    // 检查是否已存在冲突预定
    @Query("SELECT CASE WHEN COUNT(r) > 0 THEN true ELSE false END " +
           "FROM Reservation r " +
           "WHERE r.table.id = :tableId " +
           "AND r.reservationTime = :reservationTime " +
           "AND r.status IN ('PENDING', 'CONFIRMED')")
    boolean existsConflictingReservation(
            @Param("tableId") Long tableId,
            @Param("reservationTime") LocalDateTime reservationTime);
    
    // 查找某天的所有预定
    @Query("SELECT r FROM Reservation r " +
           "WHERE DATE(r.reservationTime) = :date " +
           "AND r.table.restaurant.id = :restaurantId")
    List<Reservation> findByDateAndRestaurantId(
            @Param("date") java.time.LocalDate date,
            @Param("restaurantId") Long restaurantId);
}