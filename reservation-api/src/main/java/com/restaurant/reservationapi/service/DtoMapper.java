package com.restaurant.reservationapi.service;

import com.restaurant.reservationapi.dto.request.*;
import com.restaurant.reservationapi.dto.response.*;
import com.restaurant.reservationapi.model.*;
import java.time.LocalDateTime;
import java.util.List;

public interface DtoMapper {
    Customer toCustomer(CreateCustomerRequest request);

    CustomerResponse toCustomerResponse(Customer customer);

    Restaurant toRestaurant(CreateRestaurantRequest request);

    RestaurantResponse toRestaurantResponse(Restaurant restaurant);

    // --- Newly added: Table-related mappings ---
    RestaurantTable toRestaurantTable(CreateTableRequest request);

    TableSummaryResponse toTableSummaryResponse(RestaurantTable table);

    ReservationResponse toReservationResponse(Reservation reservation);

    TableAvailabilityResponse toTableAvailabilityResponse(LocalDateTime time, List<RestaurantTable> tables);
}