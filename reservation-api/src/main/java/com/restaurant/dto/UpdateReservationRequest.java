package com.restaurant.dto;

import com.restaurant.model.ReservationStatus;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.FutureOrPresent;
import jakarta.validation.constraints.Min;
import java.time.LocalDate;
import java.time.LocalTime;

/**
 * DTO for updating an existing reservation.
 * All fields are optional - only provided fields will be updated.
 */
@Schema(description = "Request to update an existing reservation (all fields are optional)")
public class UpdateReservationRequest {

    @Schema(description = "New table ID", example = "2")
    private Long tableId;

    @Schema(description = "New reservation date (YYYY-MM-DD)", example = "2025-12-26")
    @FutureOrPresent(message = "Reservation date cannot be in the past")
    private LocalDate reservationDate;

    @Schema(description = "New reservation time (HH:mm:ss)", example = "19:00:00")
    private LocalTime reservationTime;

    @Schema(description = "New number of guests", example = "3", minimum = "1")
    @Min(value = 1, message = "Number of guests must be at least 1")
    private Integer numberOfGuests;

    @Schema(description = "New reservation status", example = "CONFIRMED")
    private ReservationStatus status;

    @Schema(description = "Updated special requests", example = "Quiet table preferred")
    private String specialRequests;

    public UpdateReservationRequest() {
    }

    public Long getTableId() {
        return tableId;
    }

    public void setTableId(Long tableId) {
        this.tableId = tableId;
    }

    public LocalDate getReservationDate() {
        return reservationDate;
    }

    public void setReservationDate(LocalDate reservationDate) {
        this.reservationDate = reservationDate;
    }

    public LocalTime getReservationTime() {
        return reservationTime;
    }

    public void setReservationTime(LocalTime reservationTime) {
        this.reservationTime = reservationTime;
    }

    public Integer getNumberOfGuests() {
        return numberOfGuests;
    }

    public void setNumberOfGuests(Integer numberOfGuests) {
        this.numberOfGuests = numberOfGuests;
    }

    public ReservationStatus getStatus() {
        return status;
    }

    public void setStatus(ReservationStatus status) {
        this.status = status;
    }

    public String getSpecialRequests() {
        return specialRequests;
    }

    public void setSpecialRequests(String specialRequests) {
        this.specialRequests = specialRequests;
    }
}

