package com.example.reservation_api.dto.response;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class TableResponse {
    private Long id;
    
    private String name; 
    
    private Integer capacity;
    
    private Long restaurantId; 
}