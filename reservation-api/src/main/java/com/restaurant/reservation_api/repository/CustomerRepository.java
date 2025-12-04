package com.restaurant.reservation_api.repository;

import com.restaurant.reservation_api.model.entity.Customer;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface CustomerRepository extends JpaRepository<Customer, Long> {

    // 根据邮箱查找客户（用于登录或获取信息）
    Optional<Customer> findByEmail(String email);

    // 检查邮箱是否存在（用于注册时的校验）
    boolean existsByEmail(String email);
}