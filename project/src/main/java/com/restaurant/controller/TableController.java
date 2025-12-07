package com.restaurant.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import java.util.List;
import java.util.stream.Collectors;

import com.restaurant.model.Table;
import com.restaurant.service.TableService;
import com.restaurant.dto.request.TableRequest;
import com.restaurant.dto.response.TableResponse;

@RestController
@RequestMapping("/tables")
public class TableController {

    @Autowired
    private TableService tableService;

    @PostMapping
    public TableResponse createTable(@RequestBody TableRequest request) {
        Table t = tableService.createTable(request.getTableNumber(), request.getCapacity(), request.getRestaurantId());
        return toResponse(t);
    }

    @GetMapping("/{id}")
    public TableResponse getTable(@PathVariable Long id) {
        return toResponse(tableService.getTableById(id));
    }

    @GetMapping
    public List<TableResponse> getAllTables() {
        return tableService.getAllTables()
            .stream().map(this::toResponse).collect(Collectors.toList());
    }

    private TableResponse toResponse(Table t) {
        TableResponse resp = new TableResponse();
        resp.setId(t.getId());
        resp.setTableNumber(t.getTableNumber());
        resp.setCapacity(t.getCapacity());
        resp.setRestaurantId(t.getRestaurant().getId());
        return resp;
    }
}
