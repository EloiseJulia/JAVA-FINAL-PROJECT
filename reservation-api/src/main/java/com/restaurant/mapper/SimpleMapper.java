package com.restaurant.mapper;

import com.restaurant.dto.response.*;
import com.restaurant.model.*;

import java.util.stream.Collectors;

public final class SimpleMapper {
    private SimpleMapper() {
    }

    public static RestaurantResponse toRestaurantResponse(Restaurant r) {
        java.util.List<com.restaurant.dto.response.RestaurantTableResponse> tables = (r.getTables() == null)
                ? java.util.Collections.emptyList()
                : r.getTables().stream()
                        .map(t -> new RestaurantTableResponse(t.getId(), t.getTableNumber(), t.getCapacity()))
                        .collect(Collectors.toList());
        return new RestaurantResponse(r.getId(), r.getName(), r.getAddress(), r.getPhone(), r.getOpenTime(),
                r.getCloseTime(), tables);
    }

    public static CustomerResponse toCustomerResponse(Customer c) {
        return new CustomerResponse(c.getId(), c.getFullName(), c.getEmail(), c.getPhone());
    }

    public static ReservationResponse toReservationResponse(Reservation r) {
        Long tableId = (r.getTable() == null) ? null : r.getTable().getId();
        Long customerId = (r.getCustomer() == null) ? null : r.getCustomer().getId();
        return new ReservationResponse(r.getId(), r.getDate(), r.getTime(), r.getNumGuests(), r.getDurationMinutes(),
                r.getStatus(), tableId, customerId);
    }
}
