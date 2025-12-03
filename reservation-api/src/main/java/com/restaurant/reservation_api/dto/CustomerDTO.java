package com.restaurant.reservation_api.dto;

import lombok.Value;

@Value
public class CustomerDTO {
    Long id;
    String name;
    String email;
    String phone;
}