package com.restaurant.dto;

import com.restaurant.model.Reservation;
import com.restaurant.model.ReservationStatus;
import io.swagger.v3.oas.annotations.media.Schema;
import java.time.LocalDate;
import java.time.LocalTime;

/**
 * DTO for reservation responses.
 * Includes related entity information without exposing internal relationships.
 */
@Schema(description = "Reservation information with related customer, table, and restaurant details")
public class ReservationResponse {

    @Schema(description = "Reservation ID", example = "1")
    private Long id;
    
    @Schema(description = "Customer ID", example = "1")
    private Long customerId;
    
    @Schema(description = "Customer name", example = "John Doe")
    private String customerName;
    
    @Schema(description = "Customer email", example = "john@example.com")
    private String customerEmail;
    
    @Schema(description = "Table ID", example = "1")
    private Long tableId;
    
    @Schema(description = "Table number", example = "T1")
    private String tableNumber;
    
    @Schema(description = "Table capacity", example = "4")
    private Integer tableCapacity;
    
    @Schema(description = "Restaurant ID", example = "1")
    private Long restaurantId;
    
    @Schema(description = "Restaurant name", example = "Le Gourmet")
    private String restaurantName;
    
    @Schema(description = "Reservation date", example = "2025-12-25")
    private LocalDate reservationDate;
    
    @Schema(description = "Reservation time", example = "18:00:00")
    private LocalTime reservationTime;
    
    @Schema(description = "Number of guests", example = "2")
    private Integer numberOfGuests;
    
    @Schema(description = "Reservation status", example = "PENDING")
    private ReservationStatus status;
    
    @Schema(description = "Special requests", example = "Window seat preferred")
    private String specialRequests;

    public ReservationResponse() {
    }

    /**
     * Creates a ReservationResponse from a Reservation entity.
     *
     * @param reservation the reservation entity
     * @return the reservation response DTO
     */
    public static ReservationResponse fromEntity(Reservation reservation) {
        ReservationResponse response = new ReservationResponse();
        response.setId(reservation.getId());
        response.setReservationDate(reservation.getReservationDate());
        response.setReservationTime(reservation.getReservationTime());
        response.setNumberOfGuests(reservation.getNumberOfGuests());
        response.setStatus(reservation.getStatus());
        response.setSpecialRequests(reservation.getSpecialRequests());

        if (reservation.getCustomer() != null) {
            response.setCustomerId(reservation.getCustomer().getId());
            response.setCustomerName(reservation.getCustomer().getName());
            response.setCustomerEmail(reservation.getCustomer().getEmail());
        }

        if (reservation.getTable() != null) {
            response.setTableId(reservation.getTable().getId());
            response.setTableNumber(reservation.getTable().getTableNumber());
            response.setTableCapacity(reservation.getTable().getCapacity());

            if (reservation.getTable().getRestaurant() != null) {
                response.setRestaurantId(reservation.getTable().getRestaurant().getId());
                response.setRestaurantName(reservation.getTable().getRestaurant().getName());
            }
        }

        return response;
    }

    // Getters and Setters
    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Long getCustomerId() {
        return customerId;
    }

    public void setCustomerId(Long customerId) {
        this.customerId = customerId;
    }

    public String getCustomerName() {
        return customerName;
    }

    public void setCustomerName(String customerName) {
        this.customerName = customerName;
    }

    public String getCustomerEmail() {
        return customerEmail;
    }

    public void setCustomerEmail(String customerEmail) {
        this.customerEmail = customerEmail;
    }

    public Long getTableId() {
        return tableId;
    }

    public void setTableId(Long tableId) {
        this.tableId = tableId;
    }

    public String getTableNumber() {
        return tableNumber;
    }

    public void setTableNumber(String tableNumber) {
        this.tableNumber = tableNumber;
    }

    public Integer getTableCapacity() {
        return tableCapacity;
    }

    public void setTableCapacity(Integer tableCapacity) {
        this.tableCapacity = tableCapacity;
    }

    public Long getRestaurantId() {
        return restaurantId;
    }

    public void setRestaurantId(Long restaurantId) {
        this.restaurantId = restaurantId;
    }

    public String getRestaurantName() {
        return restaurantName;
    }

    public void setRestaurantName(String restaurantName) {
        this.restaurantName = restaurantName;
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

