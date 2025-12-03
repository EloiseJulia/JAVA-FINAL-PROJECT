package com.restaurant.reservation_api.dto.response;

import lombok.Data;

@Data
public class CustomerResponse {
    private Long id;
    private String email;
    private String fullName;
    private String phoneNumber;
}