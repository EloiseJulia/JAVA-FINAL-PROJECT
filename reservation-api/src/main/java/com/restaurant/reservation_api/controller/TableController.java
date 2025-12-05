package com.restaurant.reservation_api.controller;

import com.restaurant.reservation_api.dto.response.TableResponse;
import com.restaurant.reservation_api.entity.TableEntity;
import com.restaurant.reservation_api.mapper.TableMapper;
import com.restaurant.reservation_api.service.TableService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/tables")
@CrossOrigin(origins = "*")
public class TableController {

    @Autowired
    private TableService tableService;

    @Autowired
    private TableMapper tableMapper;

    @PostMapping("/restaurant/{restaurantId}")
    public ResponseEntity<TableResponse> createTable(
            @PathVariable Long restaurantId,
            @Valid @RequestBody TableEntity table) {

        TableEntity createdTable = tableService.createTable(restaurantId, table);
        TableResponse response = tableMapper.toResponse(createdTable);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @GetMapping("/{id}")
    public ResponseEntity<TableResponse> getTable(@PathVariable Long id) {
        TableEntity table = tableService.getTableById(id);
        TableResponse response = tableMapper.toResponse(table);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/restaurant/{restaurantId}")
    public ResponseEntity<List<TableResponse>> getRestaurantTables(@PathVariable Long restaurantId) {
        List<TableEntity> tables = tableService.getTablesByRestaurantId(restaurantId);
        List<TableResponse> responses = tables.stream()
                .map(tableMapper::toResponse)
                .collect(Collectors.toList());
        return ResponseEntity.ok(responses);
    }

    @GetMapping("/restaurant/{restaurantId}/available")
    public ResponseEntity<List<TableResponse>> getAvailableTables(@PathVariable Long restaurantId) {
        List<TableEntity> tables = tableService.getAvailableTables(restaurantId);
        List<TableResponse> responses = tables.stream()
                .map(tableMapper::toResponse)
                .collect(Collectors.toList());
        return ResponseEntity.ok(responses);
    }

    @PutMapping("/{id}")
    public ResponseEntity<TableResponse> updateTable(
            @PathVariable Long id,
            @Valid @RequestBody TableEntity tableDetails) {

        TableEntity updatedTable = tableService.updateTable(id, tableDetails);
        TableResponse response = tableMapper.toResponse(updatedTable);
        return ResponseEntity.ok(response);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteTable(@PathVariable Long id) {
        tableService.deleteTable(id);
        return ResponseEntity.noContent().build();
    }
}
