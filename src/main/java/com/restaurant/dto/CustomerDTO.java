// src/main/java/com/restaurant/dto/CustomerDTO.java
package com.restaurant.dto;

import lombok.Data;

@Data
public class CustomerDTO {
    private Long id;
    private String name;
    private String phone;
    private String email;
}