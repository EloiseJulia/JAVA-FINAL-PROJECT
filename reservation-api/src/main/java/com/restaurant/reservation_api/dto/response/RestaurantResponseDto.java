package com.restaurant.reservation_api.dto.response;

import lombok.Data;
import java.time.LocalTime;

@Data
public class RestaurantResponseDto {
    private Long id;
    private String name;
    private String address;
    private LocalTime openingTime;
    private LocalTime closingTime;
    // 可添加列表如tables，但使用嵌套DTO避免深层暴露
}