// src/main/java/com/restaurant/service/TableService.java
package com.restaurant.service;

import com.restaurant.dto.TableDTO;
import com.restaurant.entity.Restaurant;
import com.restaurant.entity.Table;
import com.restaurant.exception.BusinessRuleException;
import com.restaurant.exception.ResourceNotFoundException;
import com.restaurant.repository.RestaurantRepository;
import com.restaurant.repository.TableRepository;

import org.apache.coyote.BadRequestException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class TableService {

    @Autowired
    private TableRepository tableRepository;

    @Autowired
    private RestaurantRepository restaurantRepository;

    public List<TableDTO> getAllTables() {
        return tableRepository.findAll().stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    public TableDTO getTableById(Long id) {
        Table table = tableRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Table not found with id " + id));
        return convertToDTO(table);
    }

    public TableDTO createTable(TableDTO tableDTO) {
        if (tableDTO.getRestaurantId() == null) {
            throw new BusinessRuleException("restaurantId is required");
        }
        Restaurant restaurant = restaurantRepository.findById(tableDTO.getRestaurantId())
                .orElseThrow(() -> new ResourceNotFoundException("Restaurant not found with id " + tableDTO.getRestaurantId()));

        Table table = convertToEntity(tableDTO);
        table.setRestaurant(restaurant);
        return convertToDTO(tableRepository.save(table));
    }

    public TableDTO updateTable(Long id, TableDTO tableDTO) {
        Table table = tableRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Table not found with id " + id));

        if (tableDTO.getRestaurantId() != null) {
            Restaurant restaurant = restaurantRepository.findById(tableDTO.getRestaurantId())
                    .orElseThrow(() -> new ResourceNotFoundException("Restaurant not found with id " + tableDTO.getRestaurantId()));
            table.setRestaurant(restaurant);
        }

        table.setTableNumber(tableDTO.getTableNumber());
        table.setCapacity(tableDTO.getCapacity());
        table.setAvailable(tableDTO.isAvailable());

        return convertToDTO(tableRepository.save(table));
    }

    public void deleteTable(Long id) {
        boolean exists = tableRepository.existsById(id);
        if (!exists) {
            throw new ResourceNotFoundException("Table not found with id " + id);
        }
        tableRepository.deleteById(id);
    }

    private TableDTO convertToDTO(Table table) {
        TableDTO dto = new TableDTO();
        dto.setId(table.getId());
        dto.setRestaurantId(table.getRestaurant().getId());
        dto.setTableNumber(table.getTableNumber());
        dto.setCapacity(table.getCapacity());
        dto.setAvailable(table.isAvailable());
        return dto;
    }

    private Table convertToEntity(TableDTO dto) {
        Table table = new Table();
        table.setTableNumber(dto.getTableNumber());
        table.setCapacity(dto.getCapacity());
        table.setAvailable(dto.isAvailable());
        return table;
    }
}