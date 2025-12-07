package com.restaurant.controller;

import com.restaurant.dto.request.CreateTableRequest;
import com.restaurant.dto.response.TableDTO;
import com.restaurant.service.TableService;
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

    @GetMapping("/restaurant/{restaurantId}")
    public ResponseEntity<List<TableDTO>> getTablesByRestaurant(
            @PathVariable Long restaurantId) {
        List<TableDTO> tables = tableService.getTablesByRestaurant(restaurantId);
        return ResponseEntity.ok(tables);
    }

    @PostMapping
    public ResponseEntity<TableDTO> createTable(
            @Valid @RequestBody CreateTableRequest request) {
        TableDTO table = tableService.createTable(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(table);
    }

    @GetMapping("/{id}")
    public ResponseEntity<TableDTO> getTableById(@PathVariable Long id) {
        TableDTO table = tableService.getTableById(id);
        return ResponseEntity.ok(table);
    }

    @GetMapping("/available")
    public ResponseEntity<List<TableDTO>> findAvailableTables(
            @RequestParam Long restaurantId,
            @RequestParam String dateTime,
            @RequestParam Integer numberOfGuests) {
        List<TableDTO> tables = tableService.findAvailableTables(
                restaurantId, dateTime, numberOfGuests);
        return ResponseEntity.ok(tables);
    }
}