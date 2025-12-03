package com.restaurant.dto.response;

import java.time.*;
import java.util.List;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonInclude;

@JsonInclude(JsonInclude.Include.NON_NULL)
public class AvailabilityResponse {
    private Long restaurantId;
    private String restaurantName;
    private LocalDate date;

    @JsonFormat(pattern = "HH:mm")
    private LocalTime startTime;

    @JsonFormat(pattern = "HH:mm")
    private LocalTime endTime;

    private Integer numberOfGuests;
    private Boolean isAvailable;
    // 这个也是还没写用String代替的
    private List<String> availableTables;
    // 这个也是还没写用String代替的
    private List<String> suggestedTimeSlots;

    private String nextAvailableDate;

}
