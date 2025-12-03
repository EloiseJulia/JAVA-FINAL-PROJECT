package com.restaurant.reservation_api.controller;

import com.restaurant.reservation_api.dto.request.CreateTableRequest;
import com.restaurant.reservation_api.dto.response.TableResponse;
import com.restaurant.reservation_api.service.TableService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api")
public class TableController {

    private final TableService tableService;

    public TableController(TableService tableService) {
        this.tableService = tableService;
    }

    @PostMapping("/restaurants/{restaurantId}/tables")
    public ResponseEntity<TableResponse> createTable(
        @PathVariable Long restaurantId,
        @Valid @RequestBody CreateTableRequest request
    ) {
        CreateTableRequest adjustedRequest = new CreateTableRequest(
            restaurantId,
            request.tableNumber(),
            request.capacity()
        );
        TableResponse response = tableService.createTable(adjustedRequest);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @GetMapping("/restaurants/{restaurantId}/tables")
    public ResponseEntity<List<TableResponse>> getTablesByRestaurant(@PathVariable Long restaurantId) {
        List<TableResponse> tables = tableService.getTablesByRestaurantId(restaurantId);
        return ResponseEntity.ok(tables);
    }

    @GetMapping("/tables/{id}")
    public ResponseEntity<TableResponse> getTableById(@PathVariable Long id) {
        TableResponse table = tableService.getTableById(id);
        return ResponseEntity.ok(table);
    }
}


