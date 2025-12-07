package com.restaurant.dto.response;

import java.time.LocalTime;
import java.util.List;

public record SlotAvailability(int slot, LocalTime start, LocalTime end, List<TableResponse> tables) {
}