package main.java.com.restaurant.repository;

import com.restaurant.model.entity.Restaurant;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface RestaurantRepository extends JpaRepository<Restaurant, Long> {

    /**
     * 根据名称查找餐厅（精确匹配）
     */
    Optional<Restaurant> findByName(String name);

    /**
     * 根据名称包含关键词查找餐厅（模糊搜索）
     */
    List<Restaurant> findByNameContainingIgnoreCase(String name);

    /**
     * 检查餐厅名称是否已存在（用于创建时的验证）
     */
    boolean existsByName(String name);

    /**
     * 获取所有餐厅及其餐桌信息（预加载）
     */
    @Query("SELECT DISTINCT r FROM Restaurant r LEFT JOIN FETCH r.tables")
    List<Restaurant> findAllWithTables();

    /**
     * 根据ID获取餐厅及其餐桌信息（预加载）
     */
    @Query("SELECT r FROM Restaurant r LEFT JOIN FETCH r.tables WHERE r.id = :id")
    Optional<Restaurant> findByIdWithTables(@Param("id") Long id);
}
