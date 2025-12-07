package com.restaurant.dto.mapper;

import com.restaurant.dto.response.CustomerResponse;
import com.restaurant.dto.response.ReservationResponse;
import com.restaurant.dto.response.RestaurantResponse;
import com.restaurant.model.Customer;
import com.restaurant.model.Reservation;
import com.restaurant.model.Restaurant;
import com.restaurant.model.Table;

import java.util.List;
import java.util.stream.Collectors;

/**
 * Utility class for mapping between entities and DTOs
 */
public final class DtoMapper {
    
    private DtoMapper() {
        // Utility class - prevent instantiation
        throw new UnsupportedOperationException("Utility class cannot be instantiated");
    }
    
    // Customer mappings
    public static CustomerResponse toCustomerResponse(Customer customer) {
        return new CustomerResponse(
                customer.getId(),
                customer.getName(),
                customer.getEmail(),
                customer.getPhone()
        );
    }
    
    // Restaurant mappings
    public static RestaurantResponse toRestaurantResponse(Restaurant restaurant) {
        return new RestaurantResponse(
                restaurant.getId(),
                restaurant.getName(),
                restaurant.getAddress(),
                restaurant.getPhone(),
                restaurant.getOpeningTime(),
                restaurant.getClosingTime(),
                restaurant.getTables().stream()
                        .map(DtoMapper::toTableResponse)
                        .collect(Collectors.toList())
        );
    }
    
    public static RestaurantResponse.TableResponse toTableResponse(Table table) {
        return new RestaurantResponse.TableResponse(
                table.getId(),
                table.getTableNumber(),
                table.getCapacity()
        );
    }
    
    public static List<RestaurantResponse> toRestaurantResponseList(List<Restaurant> restaurants) {
        return restaurants.stream()
                .map(DtoMapper::toRestaurantResponse)
                .collect(Collectors.toList());
    }
    
    // Reservation mappings
    public static ReservationResponse toReservationResponse(Reservation reservation) {
        return new ReservationResponse(
                reservation.getId(),
                reservation.getTable().getRestaurant().getName(),
                reservation.getTable().getTableNumber(),
                reservation.getCustomer().getName(),
                reservation.getReservationDate(),
                reservation.getReservationTime(),
                reservation.getNumberOfGuests(),
                reservation.getStatus(),
                reservation.getCreatedAt(),
                reservation.getUpdatedAt()
        );
    }
    
    public static List<ReservationResponse> toReservationResponseList(List<Reservation> reservations) {
        return reservations.stream()
                .map(DtoMapper::toReservationResponse)
                .collect(Collectors.toList());
    }
}

