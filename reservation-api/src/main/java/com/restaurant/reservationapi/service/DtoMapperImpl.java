package com.restaurant.reservationapi.service;

import com.restaurant.reservationapi.dto.request.*;
import com.restaurant.reservationapi.dto.response.*;
import com.restaurant.reservationapi.model.*;
import org.springframework.stereotype.Component;
import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Component
public class DtoMapperImpl implements DtoMapper {

    // ... (Other methods remain unchanged)

    @Override
    public Restaurant toRestaurant(CreateRestaurantRequest request) {
        Restaurant r = new Restaurant();
        r.setName(request.getName());
        r.setAddress(request.getAddress());
        r.setOpeningTime(request.getOpeningTime());
        r.setClosingTime(request.getClosingTime());
        return r;
    }

    // --- Newly added: Implement table conversion logic ---
    @Override
    public RestaurantTable toRestaurantTable(CreateTableRequest request) {
        RestaurantTable table = new RestaurantTable();
        table.setTableName(request.getTableName());
        table.setCapacity(request.getCapacity());
        return table;
    }

    // --- Modified: Ensure method is public ---
    @Override
    public TableSummaryResponse toTableSummaryResponse(RestaurantTable table) {
        TableSummaryResponse summary = new TableSummaryResponse();
        summary.setId(table.getId());
        summary.setTableName(table.getTableName());
        summary.setCapacity(table.getCapacity());
        return summary;
    }

    // ... (Retain other methods like toCustomer, toReservationResponse, etc.)
    // To prevent override errors, below is the critical update for
    // RestaurantResponse method:
    @Override
    public RestaurantResponse toRestaurantResponse(Restaurant r) {
        RestaurantResponse resp = new RestaurantResponse();
        resp.setId(r.getId());
        resp.setName(r.getName());
        resp.setAddress(r.getAddress());
        resp.setOpeningTime(r.getOpeningTime());
        resp.setClosingTime(r.getClosingTime());
        if (r.getTables() != null) {
            resp.setTables(r.getTables().stream()
                    .map(this::toTableSummaryResponse)
                    .collect(Collectors.toList()));
        }
        return resp;
    }

    // ... (Ensure all other Override methods exist)
    @Override
    public Customer toCustomer(CreateCustomerRequest request) {
        Customer c = new Customer();
        c.setName(request.getName());
        c.setEmail(request.getEmail());
        c.setPhone(request.getPhone());
        return c;
    }

    @Override
    public CustomerResponse toCustomerResponse(Customer customer) {
        CustomerResponse r = new CustomerResponse();
        r.setId(customer.getId());
        r.setName(customer.getName());
        r.setEmail(customer.getEmail());
        r.setPhone(customer.getPhone());
        return r;
    }

    @Override
    public ReservationResponse toReservationResponse(Reservation r) {
        ReservationResponse resp = new ReservationResponse();
        resp.setReservationId(r.getId());
        resp.setCustomerId(r.getCustomer().getId());
        resp.setTableId(r.getTable().getId());
        resp.setStartTime(r.getStartTime());
        resp.setEndTime(r.getEndTime());
        resp.setPartySize(r.getPartySize());
        resp.setStatus(r.getStatus().name());
        if (r.getTable().getRestaurant() != null) {
            resp.setRestaurantName(r.getTable().getRestaurant().getName());
        }
        return resp;
    }

    @Override
    public TableAvailabilityResponse toTableAvailabilityResponse(LocalDateTime time, List<RestaurantTable> tables) {
        TableAvailabilityResponse resp = new TableAvailabilityResponse();
        resp.setTimeSlot(time);
        resp.setAvailableTables(tables.stream()
                .map(t -> t.getTableName() + " (Cap: " + t.getCapacity() + ")")
                .collect(Collectors.toList()));
        return resp;
    }
}