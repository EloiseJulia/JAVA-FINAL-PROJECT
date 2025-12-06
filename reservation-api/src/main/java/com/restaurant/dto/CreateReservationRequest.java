package com.restaurant.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.FutureOrPresent;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import java.time.LocalDate;
import java.time.LocalTime;

/**
 * DTO for creating a new reservation.
 */
@Schema(description = "Request to create a new reservation")
public class CreateReservationRequest {

    @Schema(description = "Customer ID", example = "1", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotNull(message = "Customer ID is required")
    private Long customerId;

    @Schema(description = "Table ID", example = "1", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotNull(message = "Table ID is required")
    private Long tableId;

    @Schema(description = "Reservation date (YYYY-MM-DD)", example = "2025-12-25", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotNull(message = "Reservation date is required")
    @FutureOrPresent(message = "Reservation date cannot be in the past")
    private LocalDate reservationDate;

    @Schema(description = "Reservation time (HH:mm:ss)", example = "18:00:00", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotNull(message = "Reservation time is required")
    private LocalTime reservationTime;

    @Schema(description = "Number of guests", example = "2", requiredMode = Schema.RequiredMode.REQUIRED, minimum = "1")
    @NotNull(message = "Number of guests is required")
    @Min(value = 1, message = "Number of guests must be at least 1")
    private Integer numberOfGuests;

    @Schema(description = "Special requests or preferences", example = "Window seat preferred")
    private String specialRequests;

    public CreateReservationRequest() {
    }

    public CreateReservationRequest(Long customerId, Long tableId, LocalDate reservationDate,
                                    LocalTime reservationTime, Integer numberOfGuests,
                                    String specialRequests) {
        this.customerId = customerId;
        this.tableId = tableId;
        this.reservationDate = reservationDate;
        this.reservationTime = reservationTime;
        this.numberOfGuests = numberOfGuests;
        this.specialRequests = specialRequests;
    }

    public Long getCustomerId() {
        return customerId;
    }

    public void setCustomerId(Long customerId) {
        this.customerId = customerId;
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

    public String getSpecialRequests() {
        return specialRequests;
    }

    public void setSpecialRequests(String specialRequests) {
        this.specialRequests = specialRequests;
    }
}

