package com.restaurant.controller;

import com.restaurant.dto.CreateTableRequest;
import com.restaurant.dto.TableResponse;
import com.restaurant.dto.UpdateTableRequest;
import com.restaurant.service.RestaurantTableService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * REST controller for restaurant table management.
 */
@RestController
@RequestMapping("/api")
public class RestaurantTableController {

    private final RestaurantTableService tableService;

    public RestaurantTableController(RestaurantTableService tableService) {
        this.tableService = tableService;
    }

    @PostMapping("/restaurants/{restaurantId}/tables")
    public ResponseEntity<TableResponse> create(@PathVariable Long restaurantId,
                                                @Valid @RequestBody CreateTableRequest request) {
        TableResponse response = tableService.createTable(restaurantId, request);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @GetMapping("/restaurants/{restaurantId}/tables")
    public ResponseEntity<List<TableResponse>> getTablesByRestaurant(@PathVariable Long restaurantId) {
        List<TableResponse> tables = tableService.getTablesByRestaurant(restaurantId);
        return ResponseEntity.ok(tables);
    }

    @GetMapping("/tables/{id}")
    public ResponseEntity<TableResponse> getById(@PathVariable Long id) {
        return ResponseEntity.ok(tableService.getTable(id));
    }

    @PutMapping("/tables/{id}")
    public ResponseEntity<TableResponse> update(@PathVariable Long id,
                                                @Valid @RequestBody UpdateTableRequest request) {
        return ResponseEntity.ok(tableService.updateTable(id, request));
    }

    @DeleteMapping("/tables/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        tableService.deleteTable(id);
        return ResponseEntity.noContent().build();
    }
}

