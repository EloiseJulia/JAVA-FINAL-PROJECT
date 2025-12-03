package com.restaurant.reservationapi.repository;

import com.restaurant.reservationapi.model.Customer;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.Optional;

@Repository
public interface CustomerRepository extends JpaRepository<Customer, Long> {

    /**
     * 根据邮箱查找客户，用于注册时检查邮箱是否已被注册。
     * 
     * @param email 客户邮箱
     * @return 包含客户的 Optional
     */
    Optional<Customer> findByEmail(String email);
}