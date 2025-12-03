package com.restaurant.reservation_api.dto.response;

import lombok.Data;

@Data
public class CustomerResponse {
    
    private Long id;
    private String name;
    private String phoneNumber;
}

