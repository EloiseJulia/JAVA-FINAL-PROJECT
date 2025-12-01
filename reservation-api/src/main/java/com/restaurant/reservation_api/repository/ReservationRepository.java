package com.restaurant.reservation_api.repository;

import com.restaurant.reservation_api.entity.Reservation;
import com.restaurant.reservation_api.entity.ReservationStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface ReservationRepository extends JpaRepository<Reservation, Long> {
    
    // ✨ 查找某个用户的所有预约
    List<Reservation> findByCustomerId(Long customerId);

    // ✨ 【关键】检查冲突用的！
    // 逻辑是：查找同一张桌子 (tableId)，状态不是 CANCELLED 的，且时间冲突的预约
    // 但这个查询比较复杂，我们先写一个简单的根据时间和桌子查预约的方法
    List<Reservation> findByTableIdAndDateTimeAndStatusNot(
            Long tableId, 
            LocalDateTime dateTime, 
            ReservationStatus status
    );
}