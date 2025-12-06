// src/main/java/com/example/reservation_api/dto/response/ReservationResponse.java

package com.example.reservation_api.dto.response;

import java.time.LocalDateTime;

import com.fasterxml.jackson.annotation.JsonFormat;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class ReservationResponse {
    private Long id;
    
    // 你在 Service 层用的是 LocalDateTime，所以这里不加 @JsonFormat 也可以，
    // 但加上可以确保输出格式统一。
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime reservationTime;
    
    private Integer numberOfGuests;
    private String status;
    
    private Long customerId;
    private Long tableId;
    private Long restaurantId;

    // <<< 新增字段：修复 ServiceImpl 中的编译错误
    private String restaurantName; 
}