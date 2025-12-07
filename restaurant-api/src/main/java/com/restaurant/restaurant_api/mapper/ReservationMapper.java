package com.restaurant.restaurant_api.mapper;

import com.restaurant.restaurant_api.dto.request.reservation.CreateReservationRequest;
import com.restaurant.restaurant_api.dto.request.reservation.UpdateReservationRequest;
import com.restaurant.restaurant_api.dto.response.reservation.ReservationResponse;
import com.restaurant.restaurant_api.dto.response.reservation.ReservationSummaryResponse;
import com.restaurant.restaurant_api.model.entity.Customer;
import com.restaurant.restaurant_api.model.entity.Reservation;
import com.restaurant.restaurant_api.model.entity.RestaurantTable;
import com.restaurant.restaurant_api.model.enums.ReservationStatus;
import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;

@Component
public class ReservationMapper {

    /**
     * Convert CreateReservationRequest to Reservation entity
     * Note: customer and table need to be set separately in Service
     */
    public Reservation toEntity(CreateReservationRequest request) {
        if (request == null) {
            return null;
        }

        // Combine LocalDate and LocalTime to LocalDateTime
        LocalDateTime startDateTime = LocalDateTime.of(
                request.getReservationDate(),
                request.getStartTime());

        Reservation reservation = new Reservation();
        reservation.setStartTime(startDateTime);
        // End time will be calculated by @PrePersist (default 2 hours)
        reservation.setNumberOfGuests(request.getNumberOfGuests());
        reservation.setSpecialRequests(request.getSpecialRequests());
        reservation.setStatus(ReservationStatus.PENDING);
        // createdAt and updatedAt will be set by @PrePersist

        return reservation;
    }

    /**
     * Convert Reservation entity to ReservationResponse
     */
    public ReservationResponse toResponse(Reservation reservation) {
        if (reservation == null) {
            return null;
        }

        // Extract LocalDate and LocalTime from LocalDateTime
        LocalDate reservationDate = null;
        LocalTime startTime = null;
        LocalTime endTime = null;

        if (reservation.getStartTime() != null) {
            reservationDate = reservation.getStartTime().toLocalDate();
            startTime = reservation.getStartTime().toLocalTime();
        }

        if (reservation.getEndTime() != null) {
            endTime = reservation.getEndTime().toLocalTime();
        }

        // Build customer info
        Long customerId = null;
        String customerName = null;
        if (reservation.getCustomer() != null) {
            customerId = reservation.getCustomer().getId();
            customerName = reservation.getCustomer().getFirstName() + " " +
                    reservation.getCustomer().getLastName();
        }

        // Build table and restaurant info
        Long tableId = null;
        Integer tableNumber = null;
        Integer tableCapacity = null;
        Long restaurantId = null;
        String restaurantName = null;

        if (reservation.getTable() != null) {
            tableId = reservation.getTable().getId();
            tableNumber = reservation.getTable().getTableNumber();
            tableCapacity = reservation.getTable().getCapacity();

            if (reservation.getTable().getRestaurant() != null) {
                restaurantId = reservation.getTable().getRestaurant().getId();
                restaurantName = reservation.getTable().getRestaurant().getName();
            }
        }

        return ReservationResponse.builder()
                .id(reservation.getId())
                .reservationDate(reservationDate) // Extracted from startTime
                .startTime(startTime) // Extracted from startTime
                .endTime(endTime) // Extracted from endTime
                .numberOfGuests(reservation.getNumberOfGuests())
                .specialRequests(reservation.getSpecialRequests())
                .status(reservation.getStatus())
                .customerId(customerId)
                .customerName(customerName)
                .tableId(tableId)
                .tableNumber(tableNumber)
                .tableCapacity(tableCapacity)
                .restaurantId(restaurantId)
                .restaurantName(restaurantName)
                .createdAt(reservation.getCreatedAt())
                .updatedAt(reservation.getUpdatedAt())
                .build();
    }

    /**
     * Convert Reservation entity to ReservationSummaryResponse
     */
    public ReservationSummaryResponse toSummaryResponse(Reservation reservation) {
        if (reservation == null) {
            return null;
        }

        // Extract LocalDate and LocalTime from LocalDateTime
        LocalDate reservationDate = null;
        LocalTime startTime = null;

        if (reservation.getStartTime() != null) {
            reservationDate = reservation.getStartTime().toLocalDate();
            startTime = reservation.getStartTime().toLocalTime();
        }

        // Build customer info
        String customerName = null;
        if (reservation.getCustomer() != null) {
            customerName = reservation.getCustomer().getFirstName();
        }

        // Build restaurant info
        String restaurantName = null;
        if (reservation.getTable() != null && reservation.getTable().getRestaurant() != null) {
            restaurantName = reservation.getTable().getRestaurant().getName();
        }

        return ReservationSummaryResponse.builder()
                .id(reservation.getId())
                .reservationDate(reservationDate) // Extracted from startTime
                .startTime(startTime) // Extracted from startTime
                .numberOfGuests(reservation.getNumberOfGuests())
                .status(reservation.getStatus())
                .customerName(customerName)
                .restaurantName(restaurantName)
                .build();
    }

    /**
     * Create Reservation entity from components (used in Service)
     */
    public Reservation toEntity(Customer customer, RestaurantTable table,
            CreateReservationRequest request) {
        Reservation reservation = toEntity(request);
        reservation.setCustomer(customer);
        reservation.setTable(table);
        // Set restaurant from table
        if (table != null && table.getRestaurant() != null) {
            reservation.setRestaurant(table.getRestaurant());
        }
        return reservation;
    }

    /**
     * Create Reservation entity with custom duration
     */
    public Reservation toEntity(Customer customer, RestaurantTable table,
            CreateReservationRequest request, int durationHours) {
        Reservation reservation = toEntity(customer, table, request);

        // Override default end time calculation
        if (reservation.getStartTime() != null && durationHours > 0) {
            reservation.setEndTime(reservation.getStartTime().plusHours(durationHours));
        }

        return reservation;
    }

    /**
     * Update existing Reservation entity with UpdateReservationRequest data
     * Reservation time usually cannot be changed as it affects availability
     */
    public void updateEntityFromRequest(Reservation existingReservation, UpdateReservationRequest request) {
        if (existingReservation == null || request == null) {
            return;
        }

        if (request.getNumberOfGuests() != null) {
            existingReservation.setNumberOfGuests(request.getNumberOfGuests());
        }

        if (request.getSpecialRequests() != null) {
            existingReservation.setSpecialRequests(request.getSpecialRequests());
        }

        // updatedAt will be set by @PreUpdate in entity
    }

    /**
     * Helper method to convert LocalDateTime to separate date and time
     */
    public LocalDate extractDate(LocalDateTime dateTime) {
        return dateTime != null ? dateTime.toLocalDate() : null;
    }

    /**
     * Helper method to convert LocalDateTime to time
     */
    public LocalTime extractTime(LocalDateTime dateTime) {
        return dateTime != null ? dateTime.toLocalTime() : null;
    }

    /**
     * Helper method to combine date and time to LocalDateTime
     */
    public LocalDateTime combineDateTime(LocalDate date, LocalTime time) {
        if (date == null || time == null) {
            return null;
        }
        return LocalDateTime.of(date, time);
    }
}