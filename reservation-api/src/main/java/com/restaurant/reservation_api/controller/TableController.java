package com.restaurant.reservation_api.controller;

import com.restaurant.reservation_api.dto.response.TableResponse;
import com.restaurant.reservation_api.service.TableService;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/tables")
public class TableController {

    private final TableService tableService;

    public TableController(TableService tableService) {
        this.tableService = tableService;
    }

    @GetMapping("/{id}")
    public TableResponse getTable(@PathVariable("id") Long id) {
        var table = tableService.getTableById(id);
        return TableResponse.fromEntity(table);
    }
}
