package com.restaurant.reservation_api.dto.response;

import java.time.LocalDate;
import java.util.List;

import lombok.Data;

@Data
public class AvailabilitySlotResponse {
    private LocalDate date;
    private TimeSlotResponse timeSlot;
    private List<TableResponse> availableTables;
}