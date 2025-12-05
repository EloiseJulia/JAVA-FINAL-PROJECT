package com.example.restaurant_reservation_system.service;

import com.example.restaurant_reservation_system.exception.BusinessException;
import com.example.restaurant_reservation_system.exception.NotFoundException;
import com.example.restaurant_reservation_system.model.Table;
import com.example.restaurant_reservation_system.repository.TableRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional
public class TableService {

    private final TableRepository tableRepository;

    public TableService(TableRepository tableRepository) {
        this.tableRepository = tableRepository;
    }

    public Table getTableById(Long id) {
        return tableRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Table not found with ID: " + id));
    }
}
