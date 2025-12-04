package com.restaurant.reservation_api.repository;

import com.restaurant.reservation_api.model.Customer;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface CustomerRepository extends JpaRepository<Customer, Long> {

    // 检查邮箱是否已存在
    boolean existsByEmail(String email);

    // 检查电话是否已存在
    boolean existsByPhone(String phone);

    // 通过邮箱查找客户
    Optional<Customer> findByEmail(String email);

    // 通过电话查找客户
    Optional<Customer> findByPhone(String phone);
}