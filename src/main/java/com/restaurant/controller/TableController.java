package com.restaurant.controller;

import com.restaurant.model.Table;
import com.restaurant.service.TableService;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/restaurants/{restaurantId}/tables")
public class TableController {

    private final TableService tableService;

    public TableController(TableService tableService) {
        this.tableService = tableService;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Table addTable(@PathVariable Long restaurantId, @RequestBody Table table) {
        return tableService.addTableToRestaurant(restaurantId, table);
    }
}