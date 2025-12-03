package com.restaurant.reservation_api.dto;

import lombok.Value;

@Value
public class ErrorResponse {
    String message;
    int status;
}