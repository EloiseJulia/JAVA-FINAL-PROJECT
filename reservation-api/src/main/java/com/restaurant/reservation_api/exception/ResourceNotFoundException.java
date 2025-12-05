package com.restaurant.reservation_api.exception;


public class ResourceNotFoundException extends RuntimeException {
    
    private static final String DEFAULT_MESSAGE = "Resource not found";
    
    public ResourceNotFoundException(String message) {
        super(message);
    }
    
    public ResourceNotFoundException(String message, Throwable cause) {
        super(message, cause);
    }
    
    // Factory methods for specific resources
    public static ResourceNotFoundException forCustomer(Long customerId) {
        return new ResourceNotFoundException(
            String.format("Customer not found with ID: %d", customerId)
        );
    }
    
    public static ResourceNotFoundException forRestaurant(Long restaurantId) {
        return new ResourceNotFoundException(
            String.format("Restaurant not found with ID: %d", restaurantId)
        );
    }
    
    public static ResourceNotFoundException forTable(Long tableId) {
        return new ResourceNotFoundException(
            String.format("Table not found with ID: %d", tableId)
        );
    }
    
    public static ResourceNotFoundException forReservation(Long reservationId) {
        return new ResourceNotFoundException(
            String.format("Reservation not found with ID: %d", reservationId)
        );
    }
}