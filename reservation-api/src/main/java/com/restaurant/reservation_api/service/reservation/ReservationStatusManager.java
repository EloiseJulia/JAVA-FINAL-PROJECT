package com.restaurant.reservation_api.service.reservation;

import com.restaurant.reservation_api.exception.ValidationException;
import com.restaurant.reservation_api.model.Reservation;
import com.restaurant.reservation_api.model.ReservationStatus;
import org.springframework.stereotype.Component;

@Component
public class ReservationStatusManager {
    
    public void updateReservationStatus(Reservation reservation, String statusString) {
        ReservationStatus newStatus = parseReservationStatus(statusString);
        validateStatusTransition(reservation.getStatus(), newStatus);
        
        if (reservation.getStatus() == ReservationStatus.COMPLETED && 
            newStatus == ReservationStatus.CANCELLED) {
            throw new ValidationException("Cannot cancel a completed reservation");
        }
        
        reservation.setStatus(newStatus);
    }
    
    private ReservationStatus parseReservationStatus(String status) {
        try {
            return ReservationStatus.valueOf(status.toUpperCase());
        } catch (IllegalArgumentException e) {
            throw new ValidationException("Invalid reservation status: " + status);
        }
    }
    
    private void validateStatusTransition(ReservationStatus currentStatus, 
                                          ReservationStatus newStatus) {
        if (!isValidStatusTransition(currentStatus, newStatus)) {
            throw new ValidationException("Invalid status transition");
        }
    }
    
    private boolean isValidStatusTransition(ReservationStatus current, 
                                            ReservationStatus next) {
        switch (current) {
            case PENDING:
                return next == ReservationStatus.CONFIRMED || 
                       next == ReservationStatus.CANCELLED;
            case CONFIRMED:
                return next == ReservationStatus.COMPLETED || 
                       next == ReservationStatus.CANCELLED;
            case CANCELLED:
            case COMPLETED:
                return false;
            default:
                return false;
        }
    }
}