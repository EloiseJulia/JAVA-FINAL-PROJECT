// controller/TableController.java
package com.restaurant.controller;

import com.restaurant.dto.response.ApiResponse;
import com.restaurant.dto.response.TableResponse;
import com.restaurant.service.TableService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/restaurants/{restaurantId}/tables")
public class TableController {
    
    private final TableService tableService;
    
    public TableController(TableService tableService) {
        this.tableService = tableService;
    }
    
    @PostMapping
    public ResponseEntity<ApiResponse<TableResponse>> createTable(
            @PathVariable Long restaurantId,
            @RequestParam String tableNumber,
            @RequestParam int capacity) {
        TableResponse response = tableService.createTable(restaurantId, tableNumber, capacity);
        return ResponseEntity.status(HttpStatus.CREATED)
            .body(ApiResponse.success("Table created successfully", response));
    }
    
    @GetMapping("/{tableId}")
    public ResponseEntity<ApiResponse<TableResponse>> getTableById(
            @PathVariable Long restaurantId,
            @PathVariable Long tableId) {
        TableResponse response = tableService.getTableById(tableId);
        return ResponseEntity.ok(ApiResponse.success(response));
    }
    
    @GetMapping
    public ResponseEntity<ApiResponse<List<TableResponse>>> getTablesByRestaurantId(
            @PathVariable Long restaurantId) {
        List<TableResponse> tables = tableService.getTablesByRestaurantId(restaurantId);
        return ResponseEntity.ok(ApiResponse.success(tables));
    }
    
    @PutMapping("/{tableId}")
    public ResponseEntity<ApiResponse<TableResponse>> updateTable(
            @PathVariable Long restaurantId,
            @PathVariable Long tableId,
            @RequestParam(required = false) String tableNumber,
            @RequestParam(required = false) Integer capacity) {
        TableResponse response = tableService.updateTable(tableId, tableNumber, capacity);
        return ResponseEntity.ok(ApiResponse.success("Table updated successfully", response));
    }
    
    @DeleteMapping("/{tableId}")
    public ResponseEntity<ApiResponse<Void>> deleteTable(
            @PathVariable Long restaurantId,
            @PathVariable Long tableId) {
        tableService.deleteTable(tableId);
        return ResponseEntity.ok(ApiResponse.success("Table deleted successfully", null));
    }
}