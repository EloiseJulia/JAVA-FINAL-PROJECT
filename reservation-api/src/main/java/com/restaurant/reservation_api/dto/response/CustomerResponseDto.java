package com.restaurant.reservation_api.dto.response;

import lombok.Data;

@Data
public class CustomerResponseDto {
    private Long id;
    private String name;
    private String email;
}