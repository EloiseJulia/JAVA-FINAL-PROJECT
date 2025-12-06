package com.restaurant.reservation_api.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.restaurant.reservation_api.model.TableModel;

@Repository
public interface TableRepository extends JpaRepository<TableModel, Long> {
    Optional<TableModel> findByTableNumber(String tableNumber);

    List<TableModel> findByCapacity(Integer capacity);
}
