package com.restaurant.reservation.repository;

import com.restaurant.reservation.entity.Customer;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface CustomerRepository extends JpaRepository<Customer, Long> {

    /**
     * 根据邮箱查找顾客。用于在注册时检查邮箱是否已被使用。
     * 业务规则：Email should be unique.
     */
    Optional<Customer> findByEmail(String email);
}