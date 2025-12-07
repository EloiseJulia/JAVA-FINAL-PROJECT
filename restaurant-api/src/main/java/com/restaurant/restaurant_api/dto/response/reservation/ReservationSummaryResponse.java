package com.restaurant.restaurant_api.dto.response.reservation;

import com.restaurant.restaurant_api.model.enums.ReservationStatus;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
import java.time.LocalTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ReservationSummaryResponse {
    private Long id;
    private LocalDate reservationDate;
    private LocalTime startTime;
    private Integer numberOfGuests;
    private ReservationStatus status;
    private String customerName;
    private String restaurantName;
}