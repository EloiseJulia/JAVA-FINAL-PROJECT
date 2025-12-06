package com.restaurant.reservationapi.controller;

import com.restaurant.reservationapi.dto.request.CreateTableRequest;
import com.restaurant.reservationapi.dto.response.TableResponse;
import com.restaurant.reservationapi.service.TableService;
import jakarta.validation.Valid;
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

    // GET /api/restaurants/{restaurantId}/tables
    @GetMapping
    public List<TableResponse> getTables(@PathVariable Long restaurantId) {
        return tableService.getTablesForRestaurant(restaurantId);
    }

    // POST /api/restaurants/{restaurantId}/tables
    @PostMapping
    public ResponseEntity<TableResponse> createTable(
            @PathVariable Long restaurantId,
            @Valid @RequestBody CreateTableRequest request) {

        TableResponse created = tableService.createTable(restaurantId, request);
        return ResponseEntity.status(HttpStatus.CREATED).body(created);
    }
}
