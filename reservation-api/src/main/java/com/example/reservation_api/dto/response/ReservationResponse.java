package com.example.reservation_api.dto.response;

import java.time.LocalDateTime;

import com.fasterxml.jackson.annotation.JsonFormat;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class ReservationResponse {
    private Long id;
    
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime reservationTime;
    
    private Integer numberOfGuests;
    private String status;
    
    private Long customerId;
    private Long tableId;
    private Long restaurantId;
}