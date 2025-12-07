package com.restaurant.dto.response;

import lombok.Data;
@Data
public class CustomerResponse {
    private Long id;
    private String name;
    private String phone;
    private String email;
}