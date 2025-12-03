package com.restaurant.reservation_api.repository;

import com.restaurant.reservation_api.entity.Customer;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;

public interface CustomerRepository extends JpaRepository<Customer, Long> {
    Optional<Customer> findByEmail(String email);// 自动生成查询方法：根据Email查找
}