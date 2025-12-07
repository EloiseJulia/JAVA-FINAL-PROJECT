package com.resturant.reservation_api.controller;

import com.resturant.reservation_api.dto.request.CreateTableRequest;
import com.resturant.reservation_api.dto.response.TableResponse;
import com.resturant.reservation_api.model.enums.TableStatus;
import com.resturant.reservation_api.service.TableService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/tables")
@Tag(name = "Table Management", description = "APIs for managing restaurant tables")
public class TableController {

    private final TableService tableService;

    public TableController(TableService tableService) {
        this.tableService = tableService;
    }

    /**
     * Get all tables
     */
    @GetMapping
    @Operation(summary = "Get all tables", description = "Retrieve a list of all tables")
    @ApiResponse(responseCode = "200", description = "Successfully retrieved list of tables",
            content = @Content(mediaType = "application/json",
                    schema = @Schema(implementation = TableResponse.class)))
    public ResponseEntity<List<TableResponse>> getAllTables() {
        // Note: Pagination may be needed here, currently returning all
        List<TableResponse> tables = tableService.getAllTables();
        return ResponseEntity.ok(tables);
    }

    /**
     * Get table details by ID
     */
    @GetMapping("/{id}")
    @Operation(summary = "Get table by ID", description = "Retrieve detailed information about a specific table")
    @Parameter(name = "id", description = "Table ID", required = true)
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Successfully retrieved table",
                content = @Content(mediaType = "application/json",
                        schema = @Schema(implementation = TableResponse.class))),
        @ApiResponse(responseCode = "404", description = "Table not found")
    })
    public ResponseEntity<TableResponse> getTableById(@PathVariable Long id) {
        TableResponse table = tableService.getTableById(id);
        return ResponseEntity.ok(table);
    }

    /**
     * Create table
     */
    @PostMapping
    @Operation(summary = "Create a new table", description = "Add a new table to a restaurant")
    @io.swagger.v3.oas.annotations.parameters.RequestBody(description = "Table creation request",
            required = true,
            content = @Content(mediaType = "application/json",
                    schema = @Schema(implementation = CreateTableRequest.class)))
    @ApiResponses({
        @ApiResponse(responseCode = "201", description = "Table created successfully",
                content = @Content(mediaType = "application/json",
                        schema = @Schema(implementation = TableResponse.class))),
        @ApiResponse(responseCode = "400", description = "Invalid input data")
    })
    public ResponseEntity<TableResponse> createTable(
            @Valid @RequestBody CreateTableRequest request) {
        TableResponse table = tableService.createTable(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(table);
    }

    /**
     * Update table status
     */
    @PutMapping("/{id}/status")
    @Operation(summary = "Update table status", description = "Update the status of a specific table")
    @Parameter(name = "id", description = "Table ID", required = true)
    @Parameter(name = "status", description = "New table status", required = true)
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Table status updated successfully",
                content = @Content(mediaType = "application/json",
                        schema = @Schema(implementation = TableResponse.class))),
        @ApiResponse(responseCode = "400", description = "Invalid status"),
        @ApiResponse(responseCode = "404", description = "Table not found")
    })
    public ResponseEntity<TableResponse> updateTableStatus(
            @PathVariable Long id,
            @RequestParam TableStatus status) {
        TableResponse table = tableService.updateTableStatus(id, status);
        return ResponseEntity.ok(table);
    }

    /**
     * Delete table
     */
    @DeleteMapping("/{id}")
    @Operation(summary = "Delete table", description = "Remove a table from the system")
    @Parameter(name = "id", description = "Table ID", required = true)
    @ApiResponses({
        @ApiResponse(responseCode = "204", description = "Table deleted successfully"),
        @ApiResponse(responseCode = "404", description = "Table not found")
    })
    public ResponseEntity<Void> deleteTable(@PathVariable Long id) {
        tableService.deleteTable(id);
        return ResponseEntity.noContent().build();
    }

    /**
     * Get available tables
     */
    @GetMapping("/available")
    @Operation(summary = "Get available tables", description = "Retrieve all available tables for a restaurant")
    @Parameter(name = "restaurantId", description = "Restaurant ID", required = true)
    @ApiResponse(responseCode = "200", description = "Successfully retrieved available tables",
            content = @Content(mediaType = "application/json",
                    schema = @Schema(implementation = TableResponse.class)))
    public ResponseEntity<List<TableResponse>> getAvailableTables(
            @RequestParam Long restaurantId) {
        List<TableResponse> tables = tableService.getAvailableTables(restaurantId);
        return ResponseEntity.ok(tables);
    }

    /**
     * Get tables by capacity
     */
    @GetMapping("/by-capacity")
    @Operation(summary = "Get tables by capacity", description = "Retrieve tables that can accommodate a minimum number of guests")
    @Parameter(name = "restaurantId", description = "Restaurant ID", required = true)
    @Parameter(name = "minCapacity", description = "Minimum capacity required", required = true)
    @ApiResponse(responseCode = "200", description = "Successfully retrieved tables by capacity",
            content = @Content(mediaType = "application/json",
                    schema = @Schema(implementation = TableResponse.class)))
    public ResponseEntity<List<TableResponse>> getTablesByCapacity(
            @RequestParam Long restaurantId,
            @RequestParam Integer minCapacity) {
        List<TableResponse> tables = tableService.getTablesByCapacity(restaurantId, minCapacity);
        return ResponseEntity.ok(tables);
    }
}