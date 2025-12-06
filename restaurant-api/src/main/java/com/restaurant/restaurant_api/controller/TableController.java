package com.restaurant.restaurant_api.controller;

import com.restaurant.restaurant_api.dto.request.CreateTableRequest;
import com.restaurant.restaurant_api.dto.response.TableResponse;
import com.restaurant.restaurant_api.model.DiningTable;
import com.restaurant.restaurant_api.service.TableService;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/restaurants/{restaurantId}/tables")
public class TableController {

    private final TableService tableService;

    public TableController(TableService tableService) {
        this.tableService = tableService;
    }

    @GetMapping
    public List<TableResponse> getTables(@PathVariable Long restaurantId) {
        return tableService.findByRestaurant(restaurantId).stream()
                .map(this::toResponseDTO)
                .collect(Collectors.toList());
    }

    @PostMapping
    public TableResponse createTable(@PathVariable Long restaurantId,
                                              @RequestBody CreateTableRequest request) {
        DiningTable table = new DiningTable();
        table.setTableNumber(request.getTableNumber());
        table.setCapacity(request.getCapacity());

        return toResponseDTO(tableService.createTable(restaurantId, table));
    }

    private TableResponse toResponseDTO(DiningTable t) {
        TableResponse dto = new TableResponse();
        dto.setId(t.getId());
        dto.setTableNumber(t.getTableNumber());
        dto.setCapacity(t.getCapacity());
        dto.setRestaurantId(t.getRestaurant().getId());
        return dto;
    }
}
