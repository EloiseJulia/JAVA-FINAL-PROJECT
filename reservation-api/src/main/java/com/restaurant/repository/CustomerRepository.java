// repository/CustomerRepository.java
package com.restaurant.repository;

import com.restaurant.model.Customer;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface CustomerRepository extends JpaRepository<Customer, Long> {
    
    // 根据邮箱查找客户（邮箱应该是唯一的）
    Optional<Customer> findByEmail(String email);
    
    // 根据电话号码查找客户
    Optional<Customer> findByPhone(String phone);
    
    // 根据姓氏查找客户
    List<Customer> findByLastNameContainingIgnoreCase(String lastName);
    
    // 根据全名查找客户
    @Query("SELECT c FROM Customer c " +
           "WHERE LOWER(c.firstName) LIKE LOWER(CONCAT('%', :firstName, '%')) " +
           "AND LOWER(c.lastName) LIKE LOWER(CONCAT('%', :lastName, '%'))")
    List<Customer> findByFullNameContaining(
            @Param("firstName") String firstName,
            @Param("lastName") String lastName);
    
    // 检查邮箱是否已存在
    boolean existsByEmail(String email);
    
    // 检查电话号码是否已存在
    boolean existsByPhone(String phone);
    
    // 根据邮箱和电话号码查找
    Optional<Customer> findByEmailAndPhone(String email, String phone);
    
    // 统计活跃客户（有成功预定的客户）
    @Query("SELECT COUNT(DISTINCT r.customer) FROM Reservation r " +
           "WHERE r.status = 'COMPLETED'")
    long countActiveCustomers();
    
    // 查找VIP客户（预定次数超过指定次数的客户）
    @Query("SELECT c FROM Customer c " +
           "JOIN c.reservations r " +
           "WHERE r.status = 'COMPLETED' " +
           "GROUP BY c " +
           "HAVING COUNT(r) >= :minReservations")
    List<Customer> findVIPCustomers(@Param("minReservations") int minReservations);
}