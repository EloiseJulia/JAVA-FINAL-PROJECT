package com.restaurant.controller;

import com.restaurant.dto.table.TableRequestDTO;
import com.restaurant.dto.table.TableResponseDTO;
import com.restaurant.mapper.TableMapper;
import com.restaurant.model.Restaurant;
import com.restaurant.model.TableEntity;
import com.restaurant.service.RestaurantService;
import com.restaurant.service.TableService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/tables")
public class TableController {
    private final TableService tableService;
    private final RestaurantService restaurantService;

    public TableController(TableService tableService, RestaurantService restaurantService) {
        this.tableService = tableService;
        this.restaurantService = restaurantService;
    }

    // Create table
    @PostMapping
    public ResponseEntity<TableResponseDTO> create(@Valid @RequestBody TableRequestDTO dto) {
        Restaurant restaurant = restaurantService.getRestaurantById(dto.getRestaurantId());
        TableEntity table = TableMapper.toEntity(dto, restaurant);
        TableEntity saved = tableService.createTable(table);
        return ResponseEntity.status(HttpStatus.CREATED).body(TableMapper.toDTO(saved));
    }

    // Get all tables
    @GetMapping
    public ResponseEntity<List<TableResponseDTO>> getAll() {
        List<TableResponseDTO> dtos = tableService.getAllTables()
                .stream()
                .map(TableMapper::toDTO)
                .collect(Collectors.toList());
        return ResponseEntity.ok(dtos);
    }

    // Get table by ID
    @GetMapping("/{id}")
    public ResponseEntity<TableResponseDTO> getOne(@PathVariable Long id) {
        TableEntity table = tableService.getTableById(id);
        return ResponseEntity.ok(TableMapper.toDTO(table));
    }

    // Update table
    @PutMapping("/{id}")
    public ResponseEntity<TableResponseDTO> update(
            @PathVariable Long id,
            @Valid @RequestBody TableRequestDTO dto) {

        TableEntity existing = tableService.getTableById(id);
        existing.setTableNumber(dto.getTableNumber());
        existing.setCapacity(dto.getCapacity());

        // Update restaurant if changed
        if (!existing.getRestaurant().getId().equals(dto.getRestaurantId())) {
            Restaurant newRestaurant = restaurantService.getRestaurantById(dto.getRestaurantId());
            existing.setRestaurant(newRestaurant);
        }

        TableEntity updated = tableService.updateTable(id, existing);
        return ResponseEntity.ok(TableMapper.toDTO(updated));
    }

    // Delete table
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        tableService.deleteTable(id);
        return ResponseEntity.noContent().build();
    }

    // Find tables by restaurant
    @GetMapping("/restaurant/{restaurantId}")
    public ResponseEntity<List<TableResponseDTO>> getByRestaurant(@PathVariable Long restaurantId) {
        List<TableResponseDTO> dtos = tableService.getTablesByRestaurant(restaurantId)
                .stream()
                .map(TableMapper::toDTO)
                .collect(Collectors.toList());
        return ResponseEntity.ok(dtos);
    }

    // Find tables with capacity >= X
    @GetMapping("/restaurant/{restaurantId}/capacity")
    public ResponseEntity<List<TableResponseDTO>> getByCapacity(
            @PathVariable Long restaurantId,
            @RequestParam int capacity) {

        List<TableResponseDTO> dtos = tableService.getTablesByCapacity(restaurantId, capacity)
                .stream()
                .map(TableMapper::toDTO)
                .collect(Collectors.toList());
        return ResponseEntity.ok(dtos);
    }
}
