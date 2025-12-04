package com.restaurant.reservation_api.model.dto;

import java.time.LocalTime;
import java.util.List;

public record AvailabilitySlotView(LocalTime startTime, LocalTime endTime, int availableCount, List<Long> availableTableIds) {
	//  availability DTO
}
