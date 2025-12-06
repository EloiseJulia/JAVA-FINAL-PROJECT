package com.restaurant.restaurant_api.repository;

import com.restaurant.restaurant_api.model.Reservation;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

public interface ReservationRepository extends JpaRepository<Reservation, Long> {

    // 查客户在某时间段的预订（用于避免客户在同一时间段重复预订）
    List<Reservation> findByCustomerIdAndReservationTimeBetween(
            Long customerId,
            LocalDateTime start,
            LocalDateTime end
    );

    // 检查某张桌子在某时间段是否有预订（时间冲突检测）
    List<Reservation> findByTableIdAndReservationTimeBetween(
            Long tableId,
            LocalDateTime start,
            LocalDateTime end
    );

    // 查某顾客所有未来预订
    List<Reservation> findByCustomerIdAndReservationTimeAfter(Long customerId, LocalDateTime now);

    // 查某顾客所有过去预订
    List<Reservation> findByCustomerIdAndReservationTimeBefore(Long customerId, LocalDateTime now);

    // 查某餐厅的所有预订（通过 table -> restaurant 关联）
    List<Reservation> findByTableRestaurantId(Long restaurantId);

    List<Reservation> findByCustomerId(long customerId);

    // 根据 id 与 customerId 查找（用于验证取消/查看权限）
    Optional<Reservation> findByIdAndCustomerId(Long id, Long customerId);

    
}

