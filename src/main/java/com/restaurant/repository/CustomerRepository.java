package main.java.com.restaurant.repository;

import com.restaurant.model.entity.Customer;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface CustomerRepository extends JpaRepository<Customer, Long> {

    /**
     * 根据邮箱查找顾客
     */
    Optional<Customer> findByEmail(String email);

    /**
     * 根据电话号码查找顾客
     */
    Optional<Customer> findByPhone(String phone);

    /**
     * 检查邮箱是否已存在
     */
    boolean existsByEmail(String email);

    /**
     * 根据姓名查找顾客（模糊搜索）
     */
    List<Customer> findByNameContainingIgnoreCase(String name);

    /**
     * 获取顾客及其所有预订信息
     */
    @Query("SELECT DISTINCT c FROM Customer c LEFT JOIN FETCH c.reservations WHERE c.id = :id")
    Optional<Customer> findByIdWithReservations(@Param("id") Long id);

    /**
     * 根据邮箱和电话号码查找顾客
     */
    Optional<Customer> findByEmailAndPhone(String email, String phone);
}