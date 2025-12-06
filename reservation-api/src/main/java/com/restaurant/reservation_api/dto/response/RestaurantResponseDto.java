package com.restaurant.reservation_api.dto.response;

import lombok.Data;
import java.time.LocalTime;
import java.util.List;

@Data
public class RestaurantResponseDto {
    private Long id;
    private String name;
    private String address;
    private LocalTime openingTime;
    private LocalTime closingTime;
    private List<TableEntityResponseDto> tables; // 新增字段
}