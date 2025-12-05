package com.restaurant.controller;

import com.restaurant.dto.request.CreateTableRequest;
import com.restaurant.dto.request.UpdateTableRequest;
import com.restaurant.dto.response.TableResponse;
import com.restaurant.model.RestaurantTable;
import com.restaurant.service.TableService;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/tables")
public class TableController {

    @Autowired
    private TableService tableService;

    @PostMapping
    public ResponseEntity<TableResponse> createTable(@RequestBody CreateTableRequest request) {
        try {
            RestaurantTable table = tableService.createTable(request);
            TableResponse response = new TableResponse(table);
            return ResponseEntity.status(HttpStatus.CREATED).body(response);
        } catch (Exception e) {
            return ResponseEntity.badRequest().build();
        }
    }

    @GetMapping("/{id}")
    public ResponseEntity<TableResponse> getTableById(@PathVariable Long id) {
        return tableService.getTableById(id)
                .map(table -> {
                    TableResponse response = new TableResponse(table);
                    return ResponseEntity.ok(response);
                })
                .orElse(ResponseEntity.notFound().build());
    }

    @GetMapping
    public ResponseEntity<List<TableResponse>> getAllTables() {
        List<TableResponse> tables = tableService.getAllTables().stream()
                .map(TableResponse::new)
                .collect(Collectors.toList());
        return ResponseEntity.ok(tables);
    }

    @GetMapping("/restaurant/{restaurantId}")
    public ResponseEntity<List<TableResponse>> getTablesByRestaurantId(@PathVariable Long restaurantId) {
        List<TableResponse> tables = tableService.getTablesByRestaurantId(restaurantId).stream()
                .map(TableResponse::new)
                .collect(Collectors.toList());
        return ResponseEntity.ok(tables);
    }

    @GetMapping("/capacity/{minCapacity}")
    public ResponseEntity<List<TableResponse>> getTablesByMinCapacity(@PathVariable int minCapacity) {
        List<TableResponse> tables = tableService.getTablesByMinCapacity(minCapacity).stream()
                .map(TableResponse::new)
                .collect(Collectors.toList());
        return ResponseEntity.ok(tables);
    }

    @PutMapping("/{id}")
    public ResponseEntity<TableResponse> updateTable(@PathVariable Long id, @RequestBody UpdateTableRequest request) {
        try {
            RestaurantTable table = tableService.updateTable(id, request);
            TableResponse response = new TableResponse(table);
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            return ResponseEntity.notFound().build();
        }
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteTable(@PathVariable Long id) {
        try {
            tableService.deleteTable(id);
            return ResponseEntity.noContent().build();
        } catch (Exception e) {
            return ResponseEntity.notFound().build();
        }
    }
}