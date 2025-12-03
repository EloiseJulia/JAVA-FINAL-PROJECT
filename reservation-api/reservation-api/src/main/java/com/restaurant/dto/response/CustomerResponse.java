package com.restaurant.dto.response;

import java.time.LocalTime;

import java.util.List;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.restaurant.model.restaurant.Address;

@JsonInclude(JsonInclude.Include.NON_NULL)
public class CustomerResponse {
    private Long id;
    private String name;
    private Address address;
    private String phone;
    private LocalTime openingTime;
    private LocalTime closingTime;
    // 这里也是一个Table类还没写，先用String替代一下
    private List<String> tables;
    private Integer totalSeats;

}
