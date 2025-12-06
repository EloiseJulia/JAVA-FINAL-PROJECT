package com.restaurant.service;

import com.restaurant.dto.response.CustomerSummaryResponse;
import com.restaurant.dto.response.ReservationResponse;
import com.restaurant.dto.response.TableSummaryResponse;
import com.restaurant.model.Customer;
import com.restaurant.model.Reservation;
import com.restaurant.model.RestaurantTable;

public class DtoMapper {

    private DtoMapper() {

    }

    public static CustomerSummaryResponse mapToCustomerSummary(Customer customer) {
        CustomerSummaryResponse dto = new CustomerSummaryResponse();
        dto.setId(customer.getId());
        dto.setName(customer.getName());
        dto.setEmail(customer.getEmail());
        return dto;
    }

    public static TableSummaryResponse mapToTableSummary(RestaurantTable table) {
        TableSummaryResponse dto = new TableSummaryResponse();
        dto.setId(table.getId());
        dto.setTableNumber(table.getTableNumber());
        dto.setCapacity(table.getCapacity());
        return dto;
    }

    public static ReservationResponse mapToReservationResponse(Reservation reservation) {
        ReservationResponse dto = new ReservationResponse();
        dto.setId(reservation.getId());

        dto.setStartTime(reservation.getStartTime());
        dto.setEndTime(reservation.getEndTime());

        dto.setNumberOfGuests(reservation.getNumberOfGuests());

        dto.setStatus(reservation.getStatus().name());

        if (reservation.getCustomer() != null) {
            dto.setCustomer(mapToCustomerSummary(reservation.getCustomer()));
        }

        if (reservation.getTable() != null) {
            dto.setTable(mapToTableSummary(reservation.getTable()));
        }

        return dto;
    }
}