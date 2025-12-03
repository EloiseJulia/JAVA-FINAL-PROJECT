package com.restaurant.reservation_api.repository;

import com.restaurant.reservation_api.model.TableEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface TableEntityRepository extends JpaRepository<TableEntity, Long> {
}