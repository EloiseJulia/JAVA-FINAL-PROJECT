package com.restaurant.restaurant_api.controller;

import com.restaurant.restaurant_api.dto.request.table.CreateTableRequest;
import com.restaurant.restaurant_api.dto.request.table.UpdateTableRequest;
import com.restaurant.restaurant_api.dto.response.table.TableResponse;
import com.restaurant.restaurant_api.dto.response.table.TableSummaryResponse;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * Controller for restaurant table management operations
 */
@RestController
@RequestMapping("/api/restaurants/{restaurantId}/tables")
public class TableController {

    @GetMapping
    public ResponseEntity<List<TableSummaryResponse>> getAllTables(
            @PathVariable Long restaurantId) {
        return ResponseEntity.status(HttpStatus.NOT_IMPLEMENTED).build();
    }

    @GetMapping("/{tableId}")
    public ResponseEntity<TableResponse> getTableById(
            @PathVariable Long restaurantId,
            @PathVariable Long tableId) {
        return ResponseEntity.status(HttpStatus.NOT_IMPLEMENTED).build();
    }

    @PostMapping
    public ResponseEntity<TableResponse> createTable(
            @PathVariable Long restaurantId,
            @Valid @RequestBody CreateTableRequest request) {
        return ResponseEntity.status(HttpStatus.NOT_IMPLEMENTED).build();
    }

    @PutMapping("/{tableId}")
    public ResponseEntity<TableResponse> updateTable(
            @PathVariable Long restaurantId,
            @PathVariable Long tableId,
            @Valid @RequestBody UpdateTableRequest request) {
        return ResponseEntity.status(HttpStatus.NOT_IMPLEMENTED).build();
    }

    @DeleteMapping("/{tableId}")
    public ResponseEntity<Void> deleteTable(
            @PathVariable Long restaurantId,
            @PathVariable Long tableId) {
        return ResponseEntity.status(HttpStatus.NOT_IMPLEMENTED).build();
    }
}