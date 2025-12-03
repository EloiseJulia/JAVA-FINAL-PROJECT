package com.restaurant.reservation_api.dto.response;

import java.time.LocalDate;
import java.time.LocalTime;

import lombok.Data;

@Data
public class ReservationResponse {
    
    private Long id;
    
    private LocalDate reservationDate;
    
    private LocalTime reservationTime;
    
    private Integer guestCount;
    
    // 客户信息
    private Long customerId;
    private String customerName;
    
    // 桌子信息
    private Long tableId;
    private String tableNumber;
    private Integer tableCapacity;
}

