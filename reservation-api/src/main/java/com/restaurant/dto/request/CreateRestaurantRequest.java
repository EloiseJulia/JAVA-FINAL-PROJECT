package com.restaurant.dto.request;

import com.fasterxml.jackson.annotation.JsonFormat;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.time.LocalTime;
import java.util.List;

public class CreateRestaurantRequest {
    @NotBlank
    public String name;
    public String address;
    public String phone;
    @NotNull
    @JsonFormat(pattern = "HH:mm:ss")
    public LocalTime openTime;
    @NotNull
    @JsonFormat(pattern = "HH:mm:ss")
    public LocalTime closeTime;

    public List<TableSpec> tables;

    public static class TableSpec {
        public Integer tableNumber;
        public Integer capacity;
    }
}

