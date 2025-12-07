package com.restaurant.reservation_api.controller;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import com.restaurant.reservation_api.entity.TableEntity;
import com.restaurant.reservation_api.service.TableService;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

@RestController
@RequestMapping("/api/restaurants/{restaurantId}/tables")
@Validated 
public class TableController {

    @Autowired
    private TableService tableService;

    @PostMapping
    public ResponseEntity<TableEntity> createTable(
            @PathVariable Long restaurantId,
            @RequestParam @NotNull(message = "Capacity must be provided") @Min(value = 1, message = "Capacity must be at least 1") Integer capacity) {
        
        TableEntity createdTable = tableService.createTable(restaurantId, capacity);
        return new ResponseEntity<>(createdTable, HttpStatus.CREATED);
    }

    @GetMapping
    public ResponseEntity<List<TableEntity>> getTablesByRestaurant(@PathVariable Long restaurantId) {
        List<TableEntity> tables = tableService.findTablesByRestaurant(restaurantId);
        return ResponseEntity.ok(tables);
    }

    @DeleteMapping("/{tableId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteTable(@PathVariable Long restaurantId, @PathVariable Long tableId) {
        tableService.deleteTable(tableId);
    }
}