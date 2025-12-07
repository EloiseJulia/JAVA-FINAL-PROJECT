package com.restaurant.restaurant_api.dto.response.reservation;

import com.restaurant.restaurant_api.model.enums.ReservationStatus;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ReservationResponse {
    private Long id;
    private LocalDate reservationDate;
    private LocalTime startTime;
    private LocalTime endTime;
    private Integer numberOfGuests;
    private String specialRequests;
    private ReservationStatus status;
    private Long customerId;
    private String customerName;
    private Long tableId;
    private Integer tableNumber;
    private Integer tableCapacity;
    private Long restaurantId;
    private String restaurantName;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}