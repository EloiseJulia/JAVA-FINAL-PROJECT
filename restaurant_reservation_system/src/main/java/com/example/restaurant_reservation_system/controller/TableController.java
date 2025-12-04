package com.example.restaurant_reservation_system.controller;

import com.example.restaurant_reservation_system.dto.response.TableResponse;
import com.example.restaurant_reservation_system.service.TableService;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/tables")
public class TableController {

    private final TableService tableService;

    public TableController(TableService tableService) {
        this.tableService = tableService;
    }

    @GetMapping("/{id}")
    public TableResponse getTable(@PathVariable Long id) {
        var table = tableService.getTableById(id);
        return TableResponse.fromEntity(table);
    }
}
