package com.restaurant.dto;

import lombok.Data;

@Data
public class RegisterCustomerRequest {
    private String name;
    private String phone;
    private String email;
}