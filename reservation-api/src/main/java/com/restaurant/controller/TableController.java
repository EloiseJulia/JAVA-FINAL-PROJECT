package com.restaurant.controller;

import com.restaurant.model.TableEntity;
import com.restaurant.service.TableService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/tables")
public class TableController {
    private final TableService tableService;

    public TableController(TableService tableService) {
        this.tableService = tableService;
    }

    // Create table
    @PostMapping
    public ResponseEntity<TableEntity> create(@RequestBody TableEntity table) {
        return ResponseEntity.ok(tableService.createTable(table));
    }

    // Get all tables
    @GetMapping
    public ResponseEntity<List<TableEntity>> getAll() {
        return ResponseEntity.ok(tableService.getAllTables());
    }

    // Get table by ID
    @GetMapping("/{id}")
    public ResponseEntity<TableEntity> getOne(@PathVariable Long id) {
        return ResponseEntity.ok(tableService.getTableById(id));
    }

    // Update table
    @PutMapping("/{id}")
    public ResponseEntity<TableEntity> update(@PathVariable Long id, @RequestBody TableEntity table) {
        return ResponseEntity.ok(tableService.updateTable(id, table));
    }

    // Delete table
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        tableService.deleteTable(id);
        return ResponseEntity.noContent().build();
    }

    // Find tables by restaurant
    @GetMapping("/restaurant/{restaurantId}")
    public ResponseEntity<List<TableEntity>> getByRestaurant(@PathVariable Long restaurantId) {
        return ResponseEntity.ok(tableService.getTablesByRestaurant(restaurantId));
    }

    // Find tables with capacity >= X
    @GetMapping("/restaurant/{restaurantId}/capacity")
    public ResponseEntity<List<TableEntity>> getByCapacity(
            @PathVariable Long restaurantId,
            @RequestParam int capacity) {
        return ResponseEntity.ok(tableService.getTablesByCapacity(restaurantId, capacity));
    }
}
