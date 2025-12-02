package com.resturant.reservation_api.repository;

import com.resturant.reservation_api.model.Customer;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface CustomerRepository extends JpaRepository<Customer, Long> {
    
    // 根据邮箱查找客户
    Optional<Customer> findByEmail(String email);
    
    // 根据电话号码查找客户
    Optional<Customer> findByPhone(String phone);
    
    // 根据姓名查找客户（模糊匹配）
    List<Customer> findByNameContaining(String name);
    
    // 检查邮箱是否已存在
    boolean existsByEmail(String email);
    
    // 检查电话号码是否已存在
    boolean existsByPhone(String phone);
    
    // 根据邮箱或电话查找客户
    Optional<Customer> findByEmailOrPhone(String email, String phone);
    
    // 查找有活跃预订的客户
    @Query("SELECT DISTINCT c FROM Customer c " +
           "JOIN c.reservations r " +
           "WHERE r.status IN ('PENDING', 'CONFIRMED')")
    List<Customer> findCustomersWithActiveReservations();
    
    // 查找预订次数最多的客户（Top N）
    @Query("SELECT c FROM Customer c " +
           "LEFT JOIN c.reservations r " +
           "GROUP BY c " +
           "ORDER BY COUNT(r) DESC")
    List<Customer> findTopCustomersByReservationCount();
    
    // 根据客户ID统计预订总数
    @Query("SELECT COUNT(r) FROM Reservation r WHERE r.customer.id = :customerId")
    long countReservationsByCustomerId(@Param("customerId") Long customerId);
    
    // 根据客户ID统计活跃预订数
    @Query("SELECT COUNT(r) FROM Reservation r " +
           "WHERE r.customer.id = :customerId " +
           "AND r.status IN ('PENDING', 'CONFIRMED')")
    long countActiveReservationsByCustomerId(@Param("customerId") Long customerId);
}
