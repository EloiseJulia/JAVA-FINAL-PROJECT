// src/main/java/com/reservation/system/repository/ReviewRepository.java

package com.restaurant.reservation.repository;

import com.restaurant.reservation.entity.Review;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface ReviewRepository extends JpaRepository<Review, Long> {

    // Bonus 3 核心查询方法：用于查找一个预订是否已经被点评
    Optional<Review> findByReservationId(Long reservationId);

    boolean existsByReservationId(Long reservationId);

    // Bonus 3 核心查询方法：用于计算餐厅平均分
    List<Review> findAllByRestaurantId(Long restaurantId);

    // 查找特定餐厅的所有评分，用于计算平均值
    @Query("SELECT AVG(r.rating) FROM Review r WHERE r.restaurant.id = :restaurantId")
    Optional<Double> findAverageRatingByRestaurantId(Long restaurantId);

    // 查找特定餐厅的点评总数
    Integer countByRestaurantId(Long restaurantId);
}