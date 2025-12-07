package com.resturant.reservation_api.controller;

import com.resturant.reservation_api.dto.request.CreateTableRequest;
import com.resturant.reservation_api.dto.response.TableResponse;
import com.resturant.reservation_api.model.enums.TableStatus;
import com.resturant.reservation_api.service.TableService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/tables")
public class TableController {

    private final TableService tableService;

    public TableController(TableService tableService) {
        this.tableService = tableService;
    }

    /**
     * Get all tables
     */
    @GetMapping
    public ResponseEntity<List<TableResponse>> getAllTables() {
        // Note: Pagination may be needed here, currently returning all
        List<TableResponse> tables = tableService.getAllTables();
        return ResponseEntity.ok(tables);
    }

    /**
     * Get table details by ID
     */
    @GetMapping("/{id}")
    public ResponseEntity<TableResponse> getTableById(@PathVariable Long id) {
        TableResponse table = tableService.getTableById(id);
        return ResponseEntity.ok(table);
    }

    /**
     * Create table
     */
    @PostMapping
    public ResponseEntity<TableResponse> createTable(
            @Valid @RequestBody CreateTableRequest request) {
        TableResponse table = tableService.createTable(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(table);
    }

    /**
     * Update table status
     */
    @PutMapping("/{id}/status")
    public ResponseEntity<TableResponse> updateTableStatus(
            @PathVariable Long id,
            @RequestParam TableStatus status) {
        TableResponse table = tableService.updateTableStatus(id, status);
        return ResponseEntity.ok(table);
    }

    /**
     * Delete table
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteTable(@PathVariable Long id) {
        tableService.deleteTable(id);
        return ResponseEntity.noContent().build();
    }

    /**
     * Get available tables
     */
    @GetMapping("/available")
    public ResponseEntity<List<TableResponse>> getAvailableTables(
            @RequestParam Long restaurantId) {
        List<TableResponse> tables = tableService.getAvailableTables(restaurantId);
        return ResponseEntity.ok(tables);
    }

    /**
     * Get tables by capacity
     */
    @GetMapping("/by-capacity")
    public ResponseEntity<List<TableResponse>> getTablesByCapacity(
            @RequestParam Long restaurantId,
            @RequestParam Integer minCapacity) {
        List<TableResponse> tables = tableService.getTablesByCapacity(restaurantId, minCapacity);
        return ResponseEntity.ok(tables);
    }
}
