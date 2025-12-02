package com.restaurant.controller;

import com.restaurant.model.dto.request.CreateTableRequest;
import com.restaurant.model.dto.response.SuccessResponse;
import com.restaurant.model.dto.response.TableResponse;
import com.restaurant.service.TableService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Slf4j
@RestController
@RequestMapping("/api/tables")
@RequiredArgsConstructor
public class TableController {

    private final TableService tableService;

    /**
     * 获取餐厅的所有餐桌
     * GET /api/tables/restaurant/{restaurantId}
     */
    @GetMapping("/restaurant/{restaurantId}")
    public ResponseEntity<SuccessResponse<List<TableResponse>>> getTablesByRestaurant(
            @PathVariable Long restaurantId) {
        log.info("GET /api/tables/restaurant/{} - Fetching tables", restaurantId);
        List<TableResponse> tables = tableService.getTablesByRestaurant(restaurantId);
        return ResponseEntity.ok(SuccessResponse.of("Tables retrieved successfully", tables));
    }

    /**
     * 创建新餐桌
     * POST /api/tables
     */
    @PostMapping
    public ResponseEntity<SuccessResponse<TableResponse>> createTable(
            @Valid @RequestBody CreateTableRequest request) {
        log.info("POST /api/tables - Creating new table: {}", request.getTableNumber());
        TableResponse table = tableService.createTable(request);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(SuccessResponse.of("Table created successfully", table));
    }

    /**
     * 获取餐桌详情
     * GET /api/tables/{id}
     */
    @GetMapping("/{id}")
    public ResponseEntity<SuccessResponse<TableResponse>> getTableById(@PathVariable Long id) {
        log.info("GET /api/tables/{} - Fetching table details", id);
        TableResponse table = tableService.getTableById(id);
        return ResponseEntity.ok(SuccessResponse.of("Table retrieved successfully", table));
    }

    /**
     * 查找可用餐桌
     * GET /api/tables/available?restaurantId=1&guests=4
     */
    @GetMapping("/available")
    public ResponseEntity<SuccessResponse<List<TableResponse>>> findAvailableTables(
            @RequestParam Long restaurantId,
            @RequestParam Integer guests) {
        log.info("GET /api/tables/available?restaurantId={}&guests={} - Finding available tables",
                restaurantId, guests);
        List<TableResponse> tables = tableService.findAvailableTables(restaurantId, guests);
        return ResponseEntity.ok(SuccessResponse.of("Available tables found", tables));
    }
}