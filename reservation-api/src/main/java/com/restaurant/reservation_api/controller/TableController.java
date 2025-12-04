package com.restaurant.reservation_api.controller;

import com.restaurant.reservation_api.dto.request.TableEntityRequestDto;
import com.restaurant.reservation_api.dto.response.TableEntityResponseDto;
import com.restaurant.reservation_api.service.TableService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/tables")
public class TableController {

    @Autowired
    private TableService tableService;

    @PostMapping
    public ResponseEntity<TableEntityResponseDto> createTable(@Valid @RequestBody TableEntityRequestDto dto) {
        TableEntityResponseDto response = tableService.createTable(dto);
        return new ResponseEntity<>(response, HttpStatus.CREATED);
    }

    // TODO: 添加GET /restaurants/{restaurantId}/tables列表餐桌（可调整路径为嵌套资源）
}