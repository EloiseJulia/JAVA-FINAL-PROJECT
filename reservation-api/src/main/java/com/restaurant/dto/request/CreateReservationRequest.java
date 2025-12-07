package com.restaurant.dto.request;

import jakarta.validation.constraints.Future;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import java.time.LocalDate;
import java.time.LocalTime;

public class CreateReservationRequest {
    
    // Validation message constants
    public static final String ERROR_RESERVATION_DATE_REQUIRED = "Reservation date is required";
    public static final String ERROR_RESERVATION_DATE_MUST_BE_FUTURE = "Reservation date must be in the future";
    public static final String ERROR_RESERVATION_TIME_REQUIRED = "Reservation time is required";
    public static final String ERROR_NUMBER_OF_GUESTS_REQUIRED = "Number of guests is required";
    public static final String ERROR_AT_LEAST_ONE_GUEST_REQUIRED = "At least 1 guest is required";
    public static final String ERROR_MAX_GUESTS_ALLOWED = "Maximum 20 guests allowed";
    public static final String ERROR_CUSTOMER_ID_REQUIRED = "Customer ID is required";
    public static final String ERROR_TABLE_ID_REQUIRED = "Table ID is required";
    
    // Validation value constants
    public static final int MIN_GUESTS = 1;
    public static final int MAX_GUESTS = 20;
    
    @NotNull(message = ERROR_RESERVATION_DATE_REQUIRED)
    @Future(message = ERROR_RESERVATION_DATE_MUST_BE_FUTURE)
    private LocalDate reservationDate;
    
    @NotNull(message = ERROR_RESERVATION_TIME_REQUIRED)
    private LocalTime reservationTime;
    
    @NotNull(message = ERROR_NUMBER_OF_GUESTS_REQUIRED)
    @Min(value = MIN_GUESTS, message = ERROR_AT_LEAST_ONE_GUEST_REQUIRED)
    @Max(value = MAX_GUESTS, message = ERROR_MAX_GUESTS_ALLOWED)
    private Integer numberOfGuests;
    
    @NotNull(message = ERROR_CUSTOMER_ID_REQUIRED)
    private Long customerId;
    
    @NotNull(message = ERROR_TABLE_ID_REQUIRED)
    private Long tableId;
    
    public CreateReservationRequest() {
    }
    
    public CreateReservationRequest(LocalDate reservationDate, LocalTime reservationTime, 
                                   Integer numberOfGuests, Long customerId, Long tableId) {
        this.reservationDate = reservationDate;
        this.reservationTime = reservationTime;
        this.numberOfGuests = numberOfGuests;
        this.customerId = customerId;
        this.tableId = tableId;
    }
    
    // Getters and Setters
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
}