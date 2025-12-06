package com.restaurant.dto.response;

public record MonthlyReportResponse(
    String restaurantName,
    String month,
    Long count
) {}
