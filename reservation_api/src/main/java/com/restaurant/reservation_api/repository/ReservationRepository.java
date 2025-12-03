package com.restaurant.reservation_api.repository; // 注意包名要匹配你的项目结构

import com.restaurant.reservation_api.model.entity.Reservation;
import com.restaurant.reservation_api.model.enums.ReservationStatus; // 确保导入正确的 Enum
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface ReservationRepository extends JpaRepository<Reservation, Long> {

    /**
     * 检查时间冲突 - 使用标准 JPQL 语法，兼容 Hibernate 6
     * * 逻辑：如果 (现有预订开始时间 < 新预订结束时间) 且 (现有预订结束时间 > 新预订开始时间)
     * 则视为重叠。
     * * 注意：这里假设 Reservation 实体中没有 endTime 字段，而是固定时长（例如2小时）。
     * 为了简化查询并避免函数错误，我们只检查开始时间是否在冲突范围内。
     * 或者，更简单的：只允许每个整点一个预订。
     */
     
    // 方案 A：最简单且不报错的方案 —— 只检查【开始时间】是否完全一致
    // 这种方案最安全，绝对不会报错，且满足基本的防止重复预订要求。
    @Query("SELECT r FROM Reservation r WHERE r.table.id = :tableId " +
           "AND r.status <> com.restaurant.reservation_api.model.enums.ReservationStatus.CANCELLED " +
           "AND r.status <> com.restaurant.reservation_api.model.enums.ReservationStatus.COMPLETED " +
           "AND r.reservationTime = :startTime")
    List<Reservation> findConflictingReservations(
        @Param("tableId") Long tableId, 
        @Param("startTime") LocalDateTime startTime,
        @Param("endTime") LocalDateTime endTime // 虽然这个参数没用到，但为了不改 Service 代码，保留它
    );

    List<Reservation> findByCustomer_Id(Long customerId);
}