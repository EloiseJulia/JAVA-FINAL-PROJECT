package com.alex.restaurant.dto.response;

import com.alex.restaurant.entity.ReservationStatus;
import lombok.AllArgsConstructor;
import lombok.Builder;  // FIXED: Ensure @Builder for .builder()
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
import java.time.LocalTime;

@Data
@Builder  // FIXED: Generates .builder()
@NoArgsConstructor
@AllArgsConstructor
public class ReservationResponse {
    private Long id;
    private LocalDate date;
    private LocalTime startTime;
    private ReservationStatus status;
    private int guests;
    private String tableNumber;
    private String customerName;
}