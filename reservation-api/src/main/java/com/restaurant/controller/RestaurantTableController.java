package com.restaurant.controller;

import com.restaurant.dto.CreateTableRequest;
import com.restaurant.dto.TableResponse;
import com.restaurant.dto.UpdateTableRequest;
import com.restaurant.service.RestaurantTableService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * REST controller for restaurant table management.
 */
@Tag(name = "Tables", description = "API for managing restaurant tables")
@RestController
@RequestMapping("/api")
public class RestaurantTableController {

    private final RestaurantTableService tableService;

    public RestaurantTableController(RestaurantTableService tableService) {
        this.tableService = tableService;
    }

    @Operation(summary = "Create a new table", description = "Creates a new table for a restaurant")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "201", description = "Table created successfully"),
            @ApiResponse(responseCode = "400", description = "Validation error"),
            @ApiResponse(responseCode = "404", description = "Restaurant not found"),
            @ApiResponse(responseCode = "409", description = "Table number already exists")
    })
    @PostMapping("/restaurants/{restaurantId}/tables")
    public ResponseEntity<TableResponse> create(@PathVariable Long restaurantId,
                                                @Valid @RequestBody CreateTableRequest request) {
        TableResponse response = tableService.createTable(restaurantId, request);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @Operation(summary = "Get tables by restaurant", description = "Retrieves all tables for a specific restaurant")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Tables retrieved successfully"),
            @ApiResponse(responseCode = "404", description = "Restaurant not found")
    })
    @GetMapping("/restaurants/{restaurantId}/tables")
    public ResponseEntity<List<TableResponse>> getTablesByRestaurant(@PathVariable Long restaurantId) {
        List<TableResponse> tables = tableService.getTablesByRestaurant(restaurantId);
        return ResponseEntity.ok(tables);
    }

    @Operation(summary = "Get table by ID", description = "Retrieves a specific table by its ID")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Table found"),
            @ApiResponse(responseCode = "404", description = "Table not found")
    })
    @GetMapping("/tables/{id}")
    public ResponseEntity<TableResponse> getById(@PathVariable Long id) {
        return ResponseEntity.ok(tableService.getTable(id));
    }

    @Operation(summary = "Update a table", description = "Updates an existing table")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Table updated successfully"),
            @ApiResponse(responseCode = "400", description = "Validation error"),
            @ApiResponse(responseCode = "404", description = "Table not found"),
            @ApiResponse(responseCode = "409", description = "Table number already exists")
    })
    @PutMapping("/tables/{id}")
    public ResponseEntity<TableResponse> update(@PathVariable Long id,
                                                @Valid @RequestBody UpdateTableRequest request) {
        return ResponseEntity.ok(tableService.updateTable(id, request));
    }

    @Operation(summary = "Delete a table", description = "Deletes a table by its ID")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "204", description = "Table deleted successfully"),
            @ApiResponse(responseCode = "404", description = "Table not found")
    })
    @DeleteMapping("/tables/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        tableService.deleteTable(id);
        return ResponseEntity.noContent().build();
    }
}

