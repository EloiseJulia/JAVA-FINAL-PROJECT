package com.restaurant.reservation_api.dto;

import lombok.Data;

@Data
public class RegisterRequestDTO {
    private String username;
    private String password;
}