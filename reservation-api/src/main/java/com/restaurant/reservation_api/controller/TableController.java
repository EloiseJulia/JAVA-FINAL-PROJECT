package com.restaurant.reservation_api.controller;

import com.restaurant.reservation_api.dto.request.TableEntityRequestDto;
import com.restaurant.reservation_api.dto.response.TableEntityResponseDto;
import com.restaurant.reservation_api.service.TableService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api")
public class TableController {

    @Autowired
    private TableService tableService;

    // Create table: POST /api/tables
    @PostMapping("/tables")
    public ResponseEntity<TableEntityResponseDto> createTable(@Valid @RequestBody TableEntityRequestDto dto) {
        TableEntityResponseDto response = tableService.createTable(dto);
        return new ResponseEntity<>(response, HttpStatus.CREATED);
    }

    // Get all tables for a restaurant: GET /api/restaurants/{restaurantId}/tables
    @GetMapping("/restaurants/{restaurantId}/tables")
    public ResponseEntity<List<TableEntityResponseDto>> getTablesByRestaurant(
            @PathVariable Long restaurantId) {
        List<TableEntityResponseDto> tables = tableService.getTablesByRestaurantId(restaurantId);
        return ResponseEntity.ok(tables);
    }
}