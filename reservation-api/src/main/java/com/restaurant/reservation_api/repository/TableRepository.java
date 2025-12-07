package com.restaurant.reservation_api.repository;

import com.restaurant.reservation_api.entity.TableEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface TableRepository extends JpaRepository<TableEntity, Long> {


    List<TableEntity> findByRestaurant_Id(Long restaurantId);
}