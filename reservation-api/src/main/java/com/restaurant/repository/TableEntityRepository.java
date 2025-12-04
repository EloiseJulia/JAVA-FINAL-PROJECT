package com.restaurant.repository;

import com.restaurant.model.TableEntity;
import org.springframework.data.jpa.repository.JpaRepository;

public interface TableEntityRepository extends JpaRepository<TableEntity, Long> {
}
