package com.restaurant.reservation_api.repository;

import com.restaurant.reservation_api.entity.Customer;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface CustomerRepository extends JpaRepository<Customer, Long> {
    // ✨ 根据邮箱查找用户（登录或查询时用）
    Optional<Customer> findByEmail(String email);

    // ✨ 检查邮箱是否已存在（注册时用）
    boolean existsByEmail(String email);
}