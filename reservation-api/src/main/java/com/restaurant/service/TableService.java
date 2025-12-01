package com.restaurant.service;

import com.restaurant.exception.NotFoundException;
import com.restaurant.model.TableEntity;
import com.restaurant.repository.TableRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class TableService {

    private final TableRepository tableRepository;

    public TableService(TableRepository tableRepository) {
        this.tableRepository = tableRepository;
    }

    @Transactional(readOnly = true)
    public TableEntity getTable(Long id) {
        return tableRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Table %d not found".formatted(id)));
    }
}
