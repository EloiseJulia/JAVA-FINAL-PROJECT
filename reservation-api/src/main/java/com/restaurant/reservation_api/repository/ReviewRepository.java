package com.restaurant.reservation_api.repository;

import com.restaurant.reservation_api.entity.Review;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ReviewRepository extends JpaRepository<Review, Long> {

    // ✅ 改进 1：使用 JPQL 查询，方法名更简洁
    // 逻辑：通过 Review -> Reservation -> Table -> Restaurant 的路径查找
    @Query("SELECT r FROM Review r WHERE r.reservation.table.restaurant.id = :restaurantId")
    List<Review> findByRestaurantId(@Param("restaurantId") Long restaurantId);

    // ✅ 改进 2：检查评论是否已存在（防止重复评论）
    boolean existsByReservationId(Long reservationId);
}