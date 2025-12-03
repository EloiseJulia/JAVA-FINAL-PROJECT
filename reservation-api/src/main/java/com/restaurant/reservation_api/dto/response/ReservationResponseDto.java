package com.restaurant.reservation_api.dto.response;

import lombok.Data;

import java.time.LocalDateTime;

@Data
public class ReservationResponseDto {
    private Long id;
    private LocalDateTime reservationTime;
    private Integer guests;
    private String status;

    // 下面这两行是解决你最后两个错误的唯一关键！
    private Long tableId;
    private Long customerId;

    // 如果你还想返回餐厅名、桌号等信息，也可以继续加字段
    private String tableNumber;
    private String customerName;
}