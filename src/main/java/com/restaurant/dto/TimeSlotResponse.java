package com.restaurant.dto;

import lombok.Data;

@Data
public class TimeSlotResponse {
    private String time;
    private int availableTables;
    private int availableForGuests;
}