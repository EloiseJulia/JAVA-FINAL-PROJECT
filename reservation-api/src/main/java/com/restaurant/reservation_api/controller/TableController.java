package com.restaurant.reservation_api.controller;

import com.restaurant.reservation_api.dto.request.TableRequest;
import com.restaurant.reservation_api.dto.response.TableResponse;
import com.restaurant.reservation_api.model.Table;
import com.restaurant.reservation_api.service.TableService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.stream.Collectors;

/**
 * REST Controller for table operations
 * Handles all HTTP requests related to tables
 */
@RestController
@RequestMapping("/api/tables")
@CrossOrigin(origins = "*", maxAge = 3600)
public class TableController {

    @Autowired
    private TableService tableService;

    /**
     * Create a new table
     * 
     * @param request the table creation request
     * @return the created table
     */
    @PostMapping
    public ResponseEntity<TableResponse> createTable(@Valid @RequestBody TableRequest request) {
        Table table = new Table();
        table.setTableNumber(request.getTableNumber());
        table.setCapacity(request.getCapacity());

        Table createdTable = tableService.createTable(request.getRestaurantId(), table);
        return new ResponseEntity<>(convertToResponse(createdTable), HttpStatus.CREATED);
    }

    /**
     * Get all tables for a specific restaurant
     * 
     * @param restaurantId the restaurant ID
     * @return list of tables
     */
    @GetMapping("/restaurant/{restaurantId}")
    public ResponseEntity<List<TableResponse>> getTablesByRestaurant(@PathVariable Long restaurantId) {
        List<Table> tables = tableService.getTablesByRestaurantId(restaurantId);
        List<TableResponse> responses = tables.stream()
                .map(this::convertToResponse)
                .collect(Collectors.toList());
        return ResponseEntity.ok(responses);
    }

    /**
     * Get a specific table by ID
     * 
     * @param id the table ID
     * @return the table if found
     */
    @GetMapping("/{id}")
    public ResponseEntity<TableResponse> getTableById(@PathVariable Long id) {
        Table table = tableService.getTableById(id);
        return ResponseEntity.ok(convertToResponse(table));
    }

    /**
     * Delete a table
     * 
     * @param id the table ID
     * @return no content
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteTable(@PathVariable Long id) {
        tableService.deleteTable(id);
        return ResponseEntity.noContent().build();
    }

    /**
     * Convert Table entity to TableResponse DTO
     * 
     * @param table the table entity
     * @return the table response DTO
     */
    private TableResponse convertToResponse(Table table) {
        return new TableResponse(
                table.getId(),
                table.getTableNumber(),
                table.getCapacity(),
                table.getRestaurant().getId());
    }
}
