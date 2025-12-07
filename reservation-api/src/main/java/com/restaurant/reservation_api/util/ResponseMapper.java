package com.restaurant.reservation_api.util;

import com.restaurant.reservation_api.dto.response.CustomerResponse;
import com.restaurant.reservation_api.dto.response.ReservationResponse;
import com.restaurant.reservation_api.dto.response.RestaurantResponse;
import com.restaurant.reservation_api.dto.response.TableResponse;
import com.restaurant.reservation_api.model.Customer;
import com.restaurant.reservation_api.model.Reservation;
import com.restaurant.reservation_api.model.Restaurant;
import com.restaurant.reservation_api.model.RestaurantTable;
import org.springframework.stereotype.Component;

import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.stream.Collectors;

/**
 * Utility class for manual entity-to-DTO mapping
 * Provides fine-grained control over mapping logic
 */
@Component
public class ResponseMapper {
    
    private static final DateTimeFormatter TIME_FORMATTER = 
        DateTimeFormatter.ofPattern("HH:mm");
    
    /**
     * Map Customer entity to CustomerResponse DTO
     */
    public CustomerResponse mapToCustomerResponse(Customer customer) {
        if (customer == null) {
            return null;
        }
        
        return CustomerResponse.builder()
            .id(customer.getId())
            .name(customer.getName())
            .email(customer.getEmail())
            .phone(customer.getPhone())
            .totalReservations(getCustomerReservationCount(customer))
            .build();
    }
    
    /**
     * Helper method to extract reservation count (keeps main method under 25 lines)
     */
    private Integer getCustomerReservationCount(Customer customer) {
        return customer.getReservations() != null ? 
            customer.getReservations().size() : 0;
    }
    
    /**
     * Map Restaurant entity to RestaurantResponse DTO
     */
    public RestaurantResponse mapToRestaurantResponse(Restaurant restaurant) {
        if (restaurant == null) {
            return null;
        }
        
        return RestaurantResponse.builder()
            .id(restaurant.getId())
            .name(restaurant.getName())
            .address(restaurant.getAddress())
            .phone(restaurant.getPhone())
            .openingTime(restaurant.getOpeningTime())
            .closingTime(restaurant.getClosingTime())
            .totalTables(getRestaurantTableCount(restaurant))
            .isOpenNow(checkIfRestaurantIsOpenNow(restaurant))
            .build();
    }
    
    /**
     * Helper method to calculate restaurant table count
     */
    private Integer getRestaurantTableCount(Restaurant restaurant) {
        return restaurant.getTables() != null ? 
            restaurant.getTables().size() : 0;
    }
    
    /**
     * Helper method to check if restaurant is open now
     */
    private Boolean checkIfRestaurantIsOpenNow(Restaurant restaurant) {
        LocalTime currentTime = LocalTime.now();
        return restaurant.isOpenAt(currentTime);
    }
    
    /**
     * Map Reservation entity to ReservationResponse DTO
     */
    public ReservationResponse mapToReservationResponse(Reservation reservation) {
        if (reservation == null) {
            return null;
        }
        
        return ReservationResponse.builder()
            .id(reservation.getId())
            .date(reservation.getDate())
            .time(reservation.getTime())
            .numberOfGuests(reservation.getNumberOfGuests())
            .status(reservation.getStatus().name())
            .customerId(getCustomerId(reservation))
            .customerName(getCustomerName(reservation))
            .restaurantId(getRestaurantId(reservation))
            .restaurantName(getRestaurantName(reservation))
            .tableId(getTableId(reservation))
            .tableNumber(getTableNumber(reservation))
            .tableCapacity(getTableCapacity(reservation))
            .build();
    }
    
    /**
     * Helper methods for reservation mapping (keeps main method concise)
     */
    private Long getCustomerId(Reservation reservation) {
        return reservation.getCustomer() != null ? 
            reservation.getCustomer().getId() : null;
    }
    
    private String getCustomerName(Reservation reservation) {
        return reservation.getCustomer() != null ? 
            reservation.getCustomer().getName() : null;
    }
    
    private Long getRestaurantId(Reservation reservation) {
        return reservation.getRestaurant() != null ? 
            reservation.getRestaurant().getId() : null;
    }
    
    private String getRestaurantName(Reservation reservation) {
        return reservation.getRestaurant() != null ? 
            reservation.getRestaurant().getName() : null;
    }
    
    private Long getTableId(Reservation reservation) {
        return reservation.getTable() != null ? 
            reservation.getTable().getId() : null;
    }
    
    private Integer getTableNumber(Reservation reservation) {
        return reservation.getTable() != null ? 
            reservation.getTable().getTableNumber() : null;
    }
    
    private Integer getTableCapacity(Reservation reservation) {
        return reservation.getTable() != null ? 
            reservation.getTable().getCapacity() : null;
    }
    
    /**
     * Map RestaurantTable entity to TableResponse DTO
     */
    public TableResponse mapToTableResponse(RestaurantTable table) {
        if (table == null) {
            return null;
        }
        
        Integer tableNum = null;
    if (table.getTableNumber() != null) {
        try {
            tableNum = Integer.valueOf(table.getTableNumber());
        } catch (NumberFormatException e) {
            tableNum = 0;
        }
    }

        return TableResponse.builder()
            .id(table.getId())
            .tableNumber(tableNum)
            .capacity(table.getCapacity())
            .restaurantId(getTableRestaurantId(table))
            .restaurantName(getTableRestaurantName(table))
            .build();
    }
    
    private Long getTableRestaurantId(RestaurantTable table) {
        return table.getRestaurant() != null ? 
            table.getRestaurant().getId() : null;
    }
    
    private String getTableRestaurantName(RestaurantTable table) {
        return table.getRestaurant() != null ? 
            table.getRestaurant().getName() : null;
    }
    
    /**
     * Batch mapping methods for lists
     */
    public List<CustomerResponse> mapToCustomerResponseList(List<Customer> customers) {
        return customers.stream()
            .map(this::mapToCustomerResponse)
            .collect(Collectors.toList());
    }
    
    public List<RestaurantResponse> mapToRestaurantResponseList(List<Restaurant> restaurants) {
        return restaurants.stream()
            .map(this::mapToRestaurantResponse)
            .collect(Collectors.toList());
    }
    
    public List<ReservationResponse> mapToReservationResponseList(List<Reservation> reservations) {
        return reservations.stream()
            .map(this::mapToReservationResponse)
            .collect(Collectors.toList());
    }
    
    /**
     * Format LocalTime to string
     */
    public String formatTime(LocalTime time) {
        if (time == null) {
            return null;
        }
        return time.format(TIME_FORMATTER);
    }
}