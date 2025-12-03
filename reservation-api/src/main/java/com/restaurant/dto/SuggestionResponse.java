package com.restaurant.dto;

import java.time.LocalTime;
import java.util.List;

public record SuggestionResponse(
        Long restaurantId,
        List<LocalTime> suggestedTimes
) {
}
